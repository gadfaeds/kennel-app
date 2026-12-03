package com.kennel.people.service;

import com.kennel.common.Tx;
import com.kennel.people.dao.AdoptionRequestDAO;
import com.kennel.people.model.AdoptionReportRow;
import com.kennel.people.model.AdoptionRequest;
import com.kennel.people.model.DogOption;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class AdoptionService {

    public static final Set<String> VALID_STATUSES =
            Set.of("Pending", "Approved", "Rejected", "Cancelled");

    private final AdoptionRequestDAO requestDAO;

    public AdoptionService(AdoptionRequestDAO requestDAO) {
        this.requestDAO = requestDAO;
    }

    public List<AdoptionRequest> getAllRequests() throws SQLException {
        return requestDAO.findAll();
    }

    public List<AdoptionRequest> getPendingRequests() throws SQLException {
        return requestDAO.findByStatus("Pending");
    }

    public List<DogOption> getAllDogsForSelection()  throws SQLException {
        return requestDAO.findAllDogsForSelection();
    }

    public void createRequest(AdoptionRequest req) throws Exception {
        validateRequest(req);
        requestDAO.insert(req);
    }

    public void updateRequest(AdoptionRequest req) throws Exception {
        if (req.getRequestId() == null) {
            throw new IllegalArgumentException("Se requiere el ID de solicitud para realizar la actualización.");
        }
        validateRequest(req);
        requestDAO.update(req);
    }

    public void deleteRequest(int requestId)  throws SQLException {
        requestDAO.delete(requestId);
    }

    public List<AdoptionReportRow> getReportByStatus(String statusFilter) throws SQLException {
        return requestDAO.getAdoptionReportByStatus(statusFilter);
    }

    public int approveRequest(int requestId, int reviewedByPersonId, LocalDate reviewDate) throws Exception {
        if (reviewDate == null) {
            throw new IllegalArgumentException("Se requiere la fecha de revisión/adopción.");
        }

        return Tx.run(conn -> {
            AdoptionRequest current = requestDAO.findByIdForUpdate(conn, requestId);
            if (current == null) {
                throw new SQLException("Solicitud de adopción #" + requestId + " no existe.");
            }
            if (!"Pending".equals(current.getRequestStatus())) {
                throw new SQLException(
                        "Perro ID" + current.getDogId() + " ya no está disponible para adopción.");
            }

            requestDAO.approveRequest(conn, requestId, reviewedByPersonId, reviewDate);
            requestDAO.markDogAdopted(conn, current.getDogId(), current.getPersonId(), reviewDate);
            return requestDAO.rejectOtherPendingRequestsForDog(
                    conn, current.getDogId(), requestId, reviewedByPersonId, reviewDate);
        });
    }

    private void validateRequest(AdoptionRequest req) {
        if (req == null) {
            throw new IllegalArgumentException("Los datos de la solicitud de adopción no pueden ser nulos.");
        }
        if (req.getDogId() <= 0) {
            throw new IllegalArgumentException("Se debe seleccionar un perro válido.");
        }
        if (req.getPersonId() <= 0) {
            throw new IllegalArgumentException("Se debe seleccionar a un solicitante válido.");
        }
        if (req.getRequestDate() == null) {
            throw new IllegalArgumentException("La fecha de la solicitud es obligatoria.");
        }
        if (req.getRequestStatus() == null || !VALID_STATUSES.contains(req.getRequestStatus())) {
            throw new IllegalArgumentException("Estado de solicitud no válido.");
        }
        if (!"Pending".equals(req.getRequestStatus()) && req.getReviewDate() != null
                && req.getReviewDate().isBefore(req.getRequestDate())) {
            throw new IllegalArgumentException("La fecha de revisión no puede ser anterior a la fecha de solicitud.");
        }
    }
}
