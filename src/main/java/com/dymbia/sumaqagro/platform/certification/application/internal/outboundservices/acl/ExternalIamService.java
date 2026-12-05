package com.dymbia.sumaqagro.platform.certification.application.internal.outboundservices.acl;

import com.dymbia.sumaqagro.platform.iam.interfaces.acl.IamContextFacade;
import org.springframework.stereotype.Service;

/**
 * Outbound service that reads the roles of IAM users for Harvest Certification.
 *
 * @since 1.3
 */
@Service("certificationExternalIamService")
public class ExternalIamService {

    private static final String DIRECTOR_ROLE = "ROLE_COOPERATIVE_DIRECTOR";
    private static final String FARMER_ROLE = "ROLE_FARMER";

    private final IamContextFacade iamContextFacade;

    public ExternalIamService(IamContextFacade iamContextFacade) {
        this.iamContextFacade = iamContextFacade;
    }

    /**
     * @param userId IAM user id
     * @return true when the user has the cooperative director role
     */
    public boolean isCooperativeDirector(Long userId) {
        return userId != null && userId > 0 && iamContextFacade.userHasRole(userId, DIRECTOR_ROLE);
    }

    /**
     * @param userId IAM user id
     * @return true when the user has the farmer role
     */
    public boolean isFarmer(Long userId) {
        return userId != null && userId > 0 && iamContextFacade.userHasRole(userId, FARMER_ROLE);
    }
}