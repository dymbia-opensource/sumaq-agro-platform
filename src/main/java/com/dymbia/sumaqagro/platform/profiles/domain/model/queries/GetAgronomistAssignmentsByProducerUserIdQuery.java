package com.dymbia.sumaqagro.platform.profiles.domain.model.queries;

/**
 * Query to get the agronomist assignments of the plots of a producer.
 *
 * @param producerUserId the user identifier of the producer
 */
public record GetAgronomistAssignmentsByProducerUserIdQuery(Long producerUserId) {
    public GetAgronomistAssignmentsByProducerUserIdQuery {
        if (producerUserId == null || producerUserId <= 0) {
            throw new IllegalArgumentException("Producer user id must be a positive number");
        }
    }
}
