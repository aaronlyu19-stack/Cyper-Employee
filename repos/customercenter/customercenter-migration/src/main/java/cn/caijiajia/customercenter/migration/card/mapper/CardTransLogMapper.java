package cn.caijiajia.customercenter.migration.card.mapper;

import cn.caijiajia.customercenter.migration.bo.card.CardBindRecordBo;
import cn.caijiajia.customercenter.migration.card.po.CardTransLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author 黄昊
 * @date 2024/6/24 4:53 PM
 */
public interface CardTransLogMapper extends BaseMapper<CardTransLog> {


    @Select("select uid, trans_type transType, trans_details transDetails, card_no cardNo, created_at createdAt FROM card_trans_log where uid = #{uid}")
    List<CardBindRecordBo> selectCardBindRecordsByUid(@Param("uid") String uid);
}
