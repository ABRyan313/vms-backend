package com.example.vms.service.files;

import com.example.vms.model.enums.DocumentStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class VehicleDocumentService {
    private DocumentStatus calculateStatus(LocalDate expiryDate) {


        if (expiryDate == null) {
            return DocumentStatus.VALID;
        }

        LocalDate today = LocalDate.now();

        if (expiryDate.isBefore(today)) {
            return DocumentStatus.EXPIRED;
        }

//       // if (!expiryDate.isAfter(today.plusDays(expiryWarningDays))) {
//            return DocumentStatus.EXPIRING_SOON;
//        }

        return DocumentStatus.VALID;
    }
}
