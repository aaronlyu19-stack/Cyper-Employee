package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.LoanLifeToken;

public interface LoanLifeTokenMapper {
    int insert(LoanLifeToken record);

    int insertSelective(LoanLifeToken record);

    LoanLifeToken selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(LoanLifeToken record);

    int updateByPrimaryKeyWithBLOBs(LoanLifeToken record);

    int updateByPrimaryKey(LoanLifeToken record);
}