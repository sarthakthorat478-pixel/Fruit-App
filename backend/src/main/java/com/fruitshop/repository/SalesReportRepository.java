package com.fruitshop.repository;

import com.fruitshop.model.SalesReport;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesReportRepository extends JpaRepository<SalesReport, Long> {

    List<SalesReport> findTop30ByOrderByReportDateDesc();
}
