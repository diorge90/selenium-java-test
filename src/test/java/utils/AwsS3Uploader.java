package utils;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.File;

public class AwsS3Uploader {

    private static final String BUCKET_NAME = "qa-evidencias-selenium-diorge-2026";
    // Asegúrate de poner la región donde creaste tu bucket (ej. US_EAST_1)
    private static final Region REGION = Region.US_EAST_2;

    public static void subirEvidencia(File archivoCaptura, String nombreEnS3) {
        // En un entorno real usaríamos variables de entorno, pero para practicar usamos esto:
        AwsBasicCredentials credentials = AwsBasicCredentials.create(
                System.getenv("AWS_ACCESS_KEY_ID"),
                System.getenv("AWS_SECRET_ACCESS_KEY")
        );

        S3Client s3 = S3Client.builder()
                .region(REGION)
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .build();

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(BUCKET_NAME)
                .key("screenshots/" + nombreEnS3) // Creará una carpeta "screenshots" en S3
                .build();

        s3.putObject(putObjectRequest, RequestBody.fromFile(archivoCaptura));
        System.out.println("Evidencia subida exitosamente a S3: " + nombreEnS3);

        s3.close();
    }
}

