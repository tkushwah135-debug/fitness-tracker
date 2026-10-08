package com.fittrack.service;

import com.fittrack.entity.SystemSetting;
import com.fittrack.repository.SystemSettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class managing key-value system settings for the application.
 */
@Service
@Transactional
public class SystemSettingService {

    private final SystemSettingRepository systemSettingRepository;
    private final ActivityLogService activityLogService;

    public SystemSettingService(SystemSettingRepository systemSettingRepository,
                                ActivityLogService activityLogService) {
        this.systemSettingRepository = systemSettingRepository;
        this.activityLogService = activityLogService;
    }

    @Transactional(readOnly = true)
    public List<SystemSetting> getAllSettings() {
        return systemSettingRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<SystemSetting> getSetting(String key) {
        return systemSettingRepository.findBySettingKey(key);
    }

    @Transactional(readOnly = true)
    public String getSettingValue(String key, String defaultValue) {
        return systemSettingRepository.findBySettingKey(key)
                .map(SystemSetting::getSettingValue)
                .orElse(defaultValue);
    }

    /**
     * Updates an existing setting or creates it if it doesn't exist.
     */
    public SystemSetting updateSetting(String key, String value) {
        SystemSetting setting = systemSettingRepository.findBySettingKey(key)
                .orElse(new SystemSetting(key, value));
        setting.setSettingValue(value);
        SystemSetting saved = systemSettingRepository.save(setting);
        activityLogService.log("SETTING_UPDATED",
                "System setting '" + key + "' set to: " + value,
                "ADMIN");
        return saved;
    }
}
