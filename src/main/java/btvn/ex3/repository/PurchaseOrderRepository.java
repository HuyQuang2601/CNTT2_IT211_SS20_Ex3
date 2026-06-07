package btvn.ex3.repository;

import btvn.ex3.entity.AppUser;
import btvn.ex3.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    List<PurchaseOrder> findByUser(AppUser user);
    
    @Query("SELECT po FROM PurchaseOrder po LEFT JOIN FETCH po.orderItems WHERE po.user = :user")
    List<PurchaseOrder> findByUserWithOrderItems(@Param("user") AppUser user);
}
