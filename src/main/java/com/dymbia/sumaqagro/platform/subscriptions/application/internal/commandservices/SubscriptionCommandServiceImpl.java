package com.dymbia.sumaqagro.platform.subscriptions.application.internal.outboundservices.acl;

import com.dymbia.sumaqagro.platform.iam.interfaces.acl.IamContextFacade;
import org.springframework.stereotype.Service;

/**
 * Outbound service that reads the roles of IAM users for Subscriptions and Payments.
 *
 * @since 1.3
 */
@Service("subscriptionsExternalIamService")
public class ExternalIamService {

    private final IamContextFacade iamContextFacade;

    public ExternalIamService(IamContextFacade iamContextFacade) {
        this.iamContextFacade = iamContextFacade;
    }

    /**
     * @param userId   IAM user id
     * @param roleName role name, for example {@code ROLE_FARMER}
     * @return true when the user has the role
     */
    public boolean hasRole(Long userId, String roleName) {
        return userId != null && userId > 0 && iamContextFacade.userHasRole(userId, roleName);
    }
}