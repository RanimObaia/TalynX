package com.emploi.services;

import com.emploi.dao.JobOfferDAO;
import com.emploi.models.JobOffer;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Business logic for job offer management.
 */
public class JobOfferService {

    private final JobOfferDAO jobOfferDAO = new JobOfferDAO();

    public JobOffer createOffer(JobOffer offer) throws SQLException {
        validate(offer);
        return jobOfferDAO.save(offer);
    }

    public List<JobOffer> getAllOffers() throws SQLException {
        return jobOfferDAO.findAll();
    }

    public Optional<JobOffer> getOfferById(int id) throws SQLException {
        return jobOfferDAO.findById(id);
    }

    public List<JobOffer> searchOffers(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) return getAllOffers();
        return jobOfferDAO.search(keyword);
    }

    public void deleteOffer(int id) throws SQLException {
        jobOfferDAO.delete(id);
    }

    private void validate(JobOffer offer) {
        if (offer.getTitle()   == null || offer.getTitle().isBlank())   throw new IllegalArgumentException("Le titre est requis.");
        if (offer.getCompany() == null || offer.getCompany().isBlank()) throw new IllegalArgumentException("L'entreprise est requise.");
    }
}
