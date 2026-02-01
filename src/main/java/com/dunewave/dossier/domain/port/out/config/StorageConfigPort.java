package com.dunewave.dossier.domain.port.out.config;

import com.dunewave.dossier.domain.model.common.StorageLocation;

public interface StorageConfigPort {

    StorageLocation getDefaultLocation();

    long getPresignedUrlExpirationMinutes();

    String getLocalBasePath();

    String getS3BucketName();

    String getS3Region();
}
