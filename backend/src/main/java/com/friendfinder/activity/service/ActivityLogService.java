package com.friendfinder.activity.service;

import com.friendfinder.activity.model.ActivityAction;
import com.friendfinder.user.model.AppUser;

public interface ActivityLogService {

    void record(AppUser user, ActivityAction action, String entityType, Long entityId, String metadataJson);
}
