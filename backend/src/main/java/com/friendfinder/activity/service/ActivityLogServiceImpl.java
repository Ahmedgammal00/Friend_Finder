package com.friendfinder.activity.service;

import com.friendfinder.activity.model.ActivityAction;
import com.friendfinder.activity.model.ActivityLog;
import com.friendfinder.activity.repository.ActivityLogRepository;
import com.friendfinder.user.model.AppUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivityLogServiceImpl implements ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(AppUser user, ActivityAction action, String entityType, Long entityId, String metadataJson) {
        activityLogRepository.save(new ActivityLog(user, action, entityType, entityId, metadataJson));
    }
}
