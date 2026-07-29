package cn.caijiajia.payment.repository.master;

import cn.caijiajia.payment.repository.dto.WechatAlertHistory;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;


public interface WechatAlertHistoryMapper {


    int insert(@Param("wechatAlertHistory") WechatAlertHistory wechatAlertHistory);

    int insertSelective(@Param("wechatAlertHistory") WechatAlertHistory wechatAlertHistory);

    int insertList(@Param("wechatAlertHistories") List<WechatAlertHistory> wechatAlertHistories);

    int update(@Param("wechatAlertHistory") WechatAlertHistory wechatAlertHistory);

    long countByCreatedAtAfterAndStatus(@Param("minCreatedAt") Date minCreatedAt, @Param("status") String status);



    int updateStatusById(@Param("updatedStatus") String updatedStatus, @Param("id") Long id);


}
