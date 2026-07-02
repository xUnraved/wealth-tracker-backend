package de.htw_berlin.wealth_tracker.repository;

import de.htw_berlin.wealth_tracker.model.PricePoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PricePointRepository extends JpaRepository<PricePoint, Long> {

    /** Findet alle Historien-Punkte eines Assets, sortiert nach Datum. */
    List<PricePoint> findByAssetIdOrderByDateAsc(Long assetId);

    /** Löscht alle Historien-Punkte eines Assets (z.B. beim Löschen des Assets). */
    void deleteByAssetId(Long assetId);
}