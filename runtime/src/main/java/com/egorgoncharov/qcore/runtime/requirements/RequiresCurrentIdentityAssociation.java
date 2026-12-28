package com.egorgoncharov.qcore.runtime.requirements;

import io.quarkus.security.identity.CurrentIdentityAssociation;

public interface RequiresCurrentIdentityAssociation {
    CurrentIdentityAssociation currentIdentityAssociation();
}
