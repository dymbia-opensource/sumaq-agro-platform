package com.dymbia.sumaqagro.platform.certification.application.internal.outboundservices.documents;

import com.dymbia.sumaqagro.platform.certification.domain.model.aggregates.HarvestBatch;

import java.time.Instant;

/** Produces a certificate document and its verification data. */
public interface CertificateDocumentRenderer {

    GeneratedCertificate generate(HarvestBatch batch, String certificateNumber, Long issuedByUserId,
                                  Instant issuedAt, String publicBaseUrl);

    byte[] renderIssued(HarvestBatch batch, String certificateNumber, Long issuedByUserId,
                        Instant issuedAt, String hash, String publicBaseUrl);

    record GeneratedCertificate(byte[] pdf, byte[] qrPng, String sha256Hash) {
    }
}
