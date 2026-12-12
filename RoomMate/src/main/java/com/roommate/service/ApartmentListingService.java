package com.roommate.service;

import com.roommate.entity.ApartmentListing;
import com.roommate.entity.User;
import com.roommate.repository.ApartmentListingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ApartmentListingService {

    private final ApartmentListingRepository apartmentListingRepository;

    public ApartmentListingService(ApartmentListingRepository apartmentListingRepository) {
        this.apartmentListingRepository = apartmentListingRepository;
    }

    public List<ApartmentListing> findByOwner(Long ownerId) {
        return apartmentListingRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId);
    }

    public Optional<ApartmentListing> findById(Long id) {
        return apartmentListingRepository.findById(id);
    }

    public List<ApartmentListing> search(String location, Integer maxRent, Integer roomCount) {
        String loc = location == null ? "" : location.trim();
        return apartmentListingRepository.searchApartments(loc, maxRent, roomCount);
    }

    public long countAll() {
        return apartmentListingRepository.count();
    }

    @Transactional
    public ApartmentListing createListing(User owner, ApartmentListing listing) {
        listing.setId(null);
        listing.setOwner(owner);
        listing.setTitle(listing.getTitle().trim());
        listing.setDescription(listing.getDescription().trim());
        listing.setAddress(listing.getAddress().trim());
        listing.setLocation(listing.getLocation().trim());
        listing.setContactPhone(listing.getContactPhone().trim());
        return apartmentListingRepository.save(listing);
    }

    @Transactional
    public ApartmentListing updateListing(Long id, User owner, ApartmentListing updated) {
        ApartmentListing existing = apartmentListingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mənzil elanı tapılmadı."));

        if (!existing.getOwner().getId().equals(owner.getId())) {
            throw new SecurityException("Bu elanı redaktə etmək icazəniz yoxdur.");
        }

        existing.setTitle(updated.getTitle().trim());
        existing.setDescription(updated.getDescription().trim());
        existing.setAddress(updated.getAddress().trim());
        existing.setLocation(updated.getLocation().trim());
        existing.setMonthlyRent(updated.getMonthlyRent());
        existing.setRoomCount(updated.getRoomCount());
        existing.setAvailableSpots(updated.getAvailableSpots());
        existing.setContactPhone(updated.getContactPhone().trim());

        return apartmentListingRepository.save(existing);
    }

    @Transactional
    public void deleteListing(Long id, User owner) {
        ApartmentListing existing = apartmentListingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mənzil elanı tapılmadı."));

        if (!existing.getOwner().getId().equals(owner.getId())) {
            throw new SecurityException("Bu elanı silmək icazəniz yoxdur.");
        }

        apartmentListingRepository.delete(existing);
    }
}
