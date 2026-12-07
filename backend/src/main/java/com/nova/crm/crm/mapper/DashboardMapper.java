package com.nova.crm.crm.mapper;

import com.nova.crm.crm.entity.Followup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface DashboardMapper {

    @Select("<script>SELECT COUNT(*) FROM crm_customer WHERE deleted = 0 " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if></script>")
    long countCustomers(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT COUNT(*) FROM crm_customer WHERE deleted = 0 " +
            "AND create_time &gt;= DATE_FORMAT(CURDATE(), '%Y-%m-01') " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if></script>")
    long countNewCustomersMonth(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT COALESCE(SUM(amount), 0) FROM crm_opportunity WHERE deleted = 0 " +
            "AND stage IN (1, 2, 3, 4) " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if></script>")
    BigDecimal openOpportunityAmount(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT COALESCE(SUM(amount), 0) FROM crm_opportunity WHERE deleted = 0 " +
            "AND stage = 5 AND close_date &gt;= DATE_FORMAT(CURDATE(), '%Y-%m-01') " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if></script>")
    BigDecimal wonAmountMonth(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT COALESCE(SUM(amount), 0) FROM crm_payment WHERE deleted = 0 " +
            "AND status = 2 AND pay_date &gt;= DATE_FORMAT(CURDATE(), '%Y-%m-01') " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if></script>")
    BigDecimal receivedAmountMonth(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT COALESCE(SUM(amount), 0) FROM crm_payment WHERE deleted = 0 AND status = 1 " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if></script>")
    BigDecimal pendingPaymentAmount(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT COUNT(*) FROM crm_payment WHERE deleted = 0 AND status = 1 " +
            "AND plan_date &lt; CURDATE() " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if></script>")
    long countOverduePayments(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT COUNT(*) FROM crm_lead WHERE deleted = 0 " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if></script>")
    long countLeads(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT COUNT(*) FROM crm_lead WHERE deleted = 0 AND status = 2 " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if></script>")
    long countFollowingLeads(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT COUNT(*) FROM crm_opportunity WHERE deleted = 0 AND stage = 5 " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if></script>")
    long countWon(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT COUNT(*) FROM crm_opportunity WHERE deleted = 0 AND stage = 6 " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if></script>")
    long countLost(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT stage, COUNT(*) AS cnt, COALESCE(SUM(amount), 0) AS amt " +
            "FROM crm_opportunity WHERE deleted = 0 " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if> " +
            "GROUP BY stage ORDER BY stage</script>")
    List<Map<String, Object>> funnel(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT DATE_FORMAT(create_time, '%Y-%m') AS ym, COUNT(*) AS cnt " +
            "FROM crm_customer WHERE deleted = 0 " +
            "AND create_time &gt;= DATE_SUB(DATE_FORMAT(CURDATE(), '%Y-%m-01'), INTERVAL 5 MONTH) " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if> " +
            "GROUP BY ym</script>")
    List<Map<String, Object>> trendCustomers(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT DATE_FORMAT(close_date, '%Y-%m') AS ym, COALESCE(SUM(amount), 0) AS amt " +
            "FROM crm_opportunity WHERE deleted = 0 AND stage = 5 AND close_date IS NOT NULL " +
            "AND close_date &gt;= DATE_SUB(DATE_FORMAT(CURDATE(), '%Y-%m-01'), INTERVAL 5 MONTH) " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if> " +
            "GROUP BY ym</script>")
    List<Map<String, Object>> trendWon(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT DATE_FORMAT(pay_date, '%Y-%m') AS ym, COALESCE(SUM(amount), 0) AS amt " +
            "FROM crm_payment WHERE deleted = 0 AND status = 2 AND pay_date IS NOT NULL " +
            "AND pay_date &gt;= DATE_SUB(DATE_FORMAT(CURDATE(), '%Y-%m-01'), INTERVAL 5 MONTH) " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if> " +
            "GROUP BY ym</script>")
    List<Map<String, Object>> trendReceived(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT COALESCE(source, '未填写') AS name, COUNT(*) AS value " +
            "FROM crm_customer WHERE deleted = 0 " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if> " +
            "GROUP BY COALESCE(source, '未填写') ORDER BY value DESC</script>")
    List<Map<String, Object>> sourceDist(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT owner_id AS ownerId, COUNT(*) AS dealCount, COALESCE(SUM(amount), 0) AS wonAmount " +
            "FROM crm_opportunity WHERE deleted = 0 AND stage = 5 " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if> " +
            "GROUP BY owner_id ORDER BY wonAmount DESC LIMIT 5</script>")
    List<Map<String, Object>> ranking(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT id, customer_id, lead_id, type, content, next_time, owner_id, create_time " +
            "FROM crm_followup WHERE deleted = 0 AND next_time IS NOT NULL " +
            "AND next_time BETWEEN DATE_SUB(NOW(), INTERVAL 2 DAY) AND DATE_ADD(NOW(), INTERVAL 7 DAY) " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if> " +
            "ORDER BY next_time ASC LIMIT 8</script>")
    List<Followup> todoFollowups(@Param("ownerId") Long ownerId);

    @Select("<script>SELECT id, customer_id, lead_id, type, content, next_time, owner_id, create_time " +
            "FROM crm_followup WHERE deleted = 0 " +
            "<if test='ownerId != null'>AND owner_id = #{ownerId}</if> " +
            "ORDER BY create_time DESC LIMIT 8</script>")
    List<Followup> recentFollowups(@Param("ownerId") Long ownerId);
}