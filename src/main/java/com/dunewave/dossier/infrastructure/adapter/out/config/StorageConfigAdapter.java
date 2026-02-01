package com.dunewave.dossier.infrastructure.adapter.out.config;

import com.dunewave.dossier.domain.model.common.StorageLocation;
import com.dunewave.dossier.domain.port.out.config.StorageConfigPort;
import com.dunewave.dossier.infrastructure.config.properties.StorageProperties;
import org.springframework.stereotype.Component;

@Component
public class StorageConfigAdapter implements StorageConfigPort {

    private final StorageProperties storageProperties;

    public StorageConfigAdapter(StorageProperties storageProperties) {
        this.storageProperties = storageProperties;
    }

    @Override
    public StorageLocation getDefaultLocation() {
        return storageProperties.getDefaultLocation();
    }

    @Override
    public long getPresignedUrlExpirationMinutes() {
        return storageProperties.getS3().getPresignedUrlExpirationMinutes();
    }

    @Override
    public String getLocalBasePath() {
        return storageProperties.getLocal().getBasePath();
    }

    @Override
    public String getS3BucketName() {
        return storageProperties.getS3().getBucketName();
    }

    @Override
    public String getS3Region() {
        return storageProperties.getS3().getRegion();
    }
}
