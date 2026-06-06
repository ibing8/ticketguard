package com.ticketguard.analytics.repository;

import com.ticketguard.analytics.model.dto.TopBuyerProjection;
import com.ticketguard.analytics.model.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalesAnalyticsRepository extends JpaRepository<TransactionEntity, String> {

    @Query(nativeQuery = true, value = """
        WITH RegionStats AS (
            SELECT 
                region_code,
                SUM(amount) as region_total_revenue
            FROM transactions
            WHERE status = 'SUCCESS' AND concert_id = :concertId
            GROUP BY region_code
        ),
        RankedBuyers AS (
            SELECT 
                t.user_id,
                t.region_code,
                SUM(t.amount) as user_spent,
                RANK() OVER(PARTITION BY t.region_code ORDER BY SUM(t.amount) DESC) as buyer_rank,
                rs.region_total_revenue
            FROM transactions t
            JOIN RegionStats rs ON t.region_code = rs.region_code
            WHERE t.status = 'SUCCESS' AND t.concert_id = :concertId
            GROUP BY t.user_id, t.region_code, rs.region_total_revenue
        )
        SELECT 
            user_id as userId, 
            region_code as regionCode, 
            user_spent as userSpent, 
            (user_spent / region_total_revenue * 100) as revenueContributionPercentage
        FROM RankedBuyers
        WHERE buyer_rank <= 5
        ORDER BY region_code ASC, buyer_rank ASC
    """)
    List<TopBuyerProjection> findTopBuyersPerRegionWithContribution(@Param("concertId") String concertId);
}