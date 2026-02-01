package com.dunewave.dossier.infrastructure.config.properties;

import com.dunewave.dossier.domain.model.common.StorageLocation;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.storage")
public class StorageProperties {

    private StorageLocation defaultLocation = StorageLocation.S3;
    private LocalProperties local = new LocalProperties();
    private S3Properties s3 = new S3Properties();

    public StorageLocation getDefaultLocation() {
        return defaultLocation;
    }

    public void setDefaultLocation(StorageLocation defaultLocation) {
        this.defaultLocation = defaultLocation;
    }

    public LocalProperties getLocal() {
        return local;
    }

    public void setLocal(LocalProperties local) {
        this.local = local;
    }

    public S3Properties getS3() {
        return s3;
    }

    public void setS3(S3Properties s3) {
        this.s3 = s3;
    }

    public static class LocalProperties {
        private String basePath = "./storage";

        public String getBasePath() {
            return basePath;
        }

        public void setBasePath(String basePath) {
            this.basePath = basePath;
        }
    }

    public static class S3Properties {
        private String bucketName;
        private String region = "us-east-1";
        private long presignedUrlExpirationMinutes = 60;

        public String getBucketName() {
            return bucketName;
        }

        public void setBucketName(String bucketName) {
            this.bucketName = bucketName;
        }

        public String getRegion() {
            return region;
        }

        public void setRegion(String region) {
            this.region = region;
        }

        public long getPresignedUrlExpirationMinutes() {
            return presignedUrlExpirationMinutes;
        }

        public void setPresignedUrlExpirationMinutes(long presignedUrlExpirationMinutes) {
            this.presignedUrlExpirationMinutes = presignedUrlExpirationMinutes;
        }
    }
}
