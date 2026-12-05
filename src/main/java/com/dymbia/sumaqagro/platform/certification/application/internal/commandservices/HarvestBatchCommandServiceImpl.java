package com.dymbia.sumaqagro.platform.certification.application.internal.commandservices;

import com.dymbia.sumaqagro.platform.certification.application.commandservices.HarvestBatchCommandService;
import com.dymbia.sumaqagro.platform.certification.application.internal.outboundservices.acl.ExternalFarmingService;
import com.dymbia.sumaqagro.platform.certification.application.internal.outboundservices.acl.ExternalIamService;
import com.dymbia.sumaqagro.platform.certification.application.internal.outboundservices.acl.ExternalProfilesService;
import com.dymbia.sumaqagro.platform.certification.domain.model.aggregates.HarvestBatch;
import com.dymbia.sumaqagro.platform.certification.domain.model.commands.CupCoffeeCommand;
import com.dymbia.sumaqagro.platform.certification.domain.model.commands.ExtractRepresentativeSampleCommand;
import com.dymbia.sumaqagro.platform.certification.domain.model.commands.GradePotatoCalibersCommand;
import com.dymbia.sumaqagro.platform.certification.domain.model.commands.RegisterHarvestBatchCommand;
import com.dymbia.sumaqagro.platform.certification.domain.model.commands.WeighHarvestBatchCommand;
import com.dymbia.sumaqagro.platform.certification.domain.model.valueobjects.CoffeeCuppingScores;
import com.dymbia.sumaqagro.platform.certification.domain.model.valueobjects.PotatoCaliberDistribution;
import com.dymbia.sumaqagro.platform.certification.domain.repositories.HarvestBatchRepository;
import com.dymbia.sumaqagro.platform.shared.application.result.ApplicationError;
import com.dymbia.sumaqagro.platform.shared.application.result.Result;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Consumer;

/**
 * Changes harvest batches and checks the rules that need another context or the database.
 * Only the director of the cooperative changes its batches.
 * Saving the batch publishes the weighed and graded domain events.
 *
 * @since 1.0
 */
@Service
public class HarvestBatchCommandServiceImpl implements HarvestBatchCommandService {

    private static final String DUPLICATE_BATCH_CODE = "A batch with this code already exists.";

    private final HarvestBatchRepository harvestBatchRepository;
    private final ExternalProfilesService externalProfilesService;
    private final ExternalFarmingService externalFarmingService;
    private final ExternalIamService externalIamService;

    public HarvestBatchCommandServiceImpl(HarvestBatchRepository harvestBatchRepository,
                                          ExternalProfilesService externalProfilesService,
                                          ExternalFarmingService externalFarmingService,
                                          ExternalIamService externalIamService) {
        this.harvestBatchRepository = harvestBatchRepository;
        this.externalProfilesService = externalProfilesService;
        this.externalFarmingService = externalFarmingService;
        this.externalIamService = externalIamService;
    }

    @Override
    @Transactional
    public Result<HarvestBatch, ApplicationError> handle(RegisterHarvestBatchCommand command) {
        if (!directs(command.directorUserId(), command.cooperativeId())) {
            return Result.failure(ApplicationError.accessDenied(
                    "HarvestBatch", "Only the director of the cooperative registers its batches."));
        }
        if (!plotBelongsToMember(command.cooperativeId(), command.memberId(), command.plotId())) {
            return Result.failure(ApplicationError.businessRuleViolation(
                    "member-plot", "The plot must belong to an active member of this cooperative."));
        }
        if (!externalProfilesService.memberBelongsToCooperative(command.cooperativeId(), command.memberId())) {
            return Result.failure(ApplicationError.businessRuleViolation(
                    "member-of-cooperative", "The member does not belong to the cooperative."));
        }
        if (harvestBatchRepository.existsByBatchCode(command.batchCode())) {
            return Result.failure(ApplicationError.conflict("HarvestBatch", DUPLICATE_BATCH_CODE));
        }
        try {
            HarvestBatch batch = harvestBatchRepository.save(new HarvestBatch(
                    command.batchCode(),
                    command.cooperativeId(),
                    command.memberId(),
                    command.plotId(),
                    command.cropType(),
                    command.harvestedOn()));
            return Result.success(batch);
        } catch (DataIntegrityViolationException exception) {
            return Result.failure(ApplicationError.conflict("HarvestBatch", DUPLICATE_BATCH_CODE));
        }
    }

    @Override
    @Transactional
    public Result<HarvestBatch, ApplicationError> handle(WeighHarvestBatchCommand command) {
        return update(command.harvestBatchId(), command.directorUserId(),
                batch -> batch.weigh(command.grossWeightKg(), command.tareKg()));
    }

    @Override
    @Transactional
    public Result<HarvestBatch, ApplicationError> handle(ExtractRepresentativeSampleCommand command) {
        return update(command.harvestBatchId(), command.directorUserId(),
                batch -> batch.extractSample(command.sampleIdentifier(), command.sampleWeightKg()));
    }

    @Override
    @Transactional
    public Result<HarvestBatch, ApplicationError> handle(GradePotatoCalibersCommand command) {
        PotatoCaliberDistribution distribution = command.distribution();
        return update(command.harvestBatchId(), command.directorUserId(), batch -> batch.gradePotato(distribution));
    }

    @Override
    @Transactional
    public Result<HarvestBatch, ApplicationError> handle(CupCoffeeCommand command) {
        CoffeeCuppingScores scores = command.scores();
        return update(command.harvestBatchId(), command.directorUserId(),
                batch -> batch.cupCoffee(scores, command.fermentDefect()));
    }

    /**
     * A director acts on the batches of the cooperative he manages.
     */
    private boolean directs(Long userId, Long cooperativeId) {
        return externalIamService.isCooperativeDirector(userId)
                && externalProfilesService.managesCooperative(userId, cooperativeId);
    }

    /**
     * The plot of the batch belongs to the producer linked to the member.
     */
    private boolean plotBelongsToMember(Long cooperativeId, Long memberId, Long plotId) {
        var ownerId = externalFarmingService.fetchOwnerUserIdByPlotId(plotId);
        return ownerId.isPresent() && externalProfilesService.fetchUserIdOfActiveMember(cooperativeId, memberId)
                .filter(ownerId.get()::equals).isPresent();
    }

    private Result<HarvestBatch, ApplicationError> update(Long harvestBatchId, Long directorUserId,
                                                          Consumer<HarvestBatch> action) {
        // A batch of another cooperative is answered as not found
        return harvestBatchRepository.findById(harvestBatchId)
                .filter(batch -> directs(directorUserId, batch.getCooperativeId()))
                .map(batch -> applyAndSave(batch, action))
                .orElseGet(() -> Result.failure(ApplicationError.notFound("HarvestBatch", String.valueOf(harvestBatchId))));
    }

    private Result<HarvestBatch, ApplicationError> applyAndSave(HarvestBatch batch, Consumer<HarvestBatch> action) {
        try {
            action.accept(batch);
            return Result.success(harvestBatchRepository.save(batch));
        } catch (IllegalStateException | IllegalArgumentException exception) {
            return Result.failure(ApplicationError.businessRuleViolation("harvest-batch", exception.getMessage()));
        } catch (DataIntegrityViolationException exception) {
            return Result.failure(ApplicationError.conflict("HarvestBatch", "The batch could not be saved."));
        }
    }
}