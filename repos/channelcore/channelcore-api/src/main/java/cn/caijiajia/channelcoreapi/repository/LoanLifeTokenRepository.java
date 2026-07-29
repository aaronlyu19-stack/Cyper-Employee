package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.repository.mapper.ApiLoanLifeTokenMapper;
import cn.caijiajia.channelcoreapi.repository.po.LoanLifeToken;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <pre>
 * 交易生命周期日志存储
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Repository
public class LoanLifeTokenRepository extends BaseRepository {

    @Autowired
    private ApiLoanLifeTokenMapper apiLoanLifeTokenMapper;

    /**
     * 保存交易生命周期日志
     *
     * @param loanLifeToken 交易生命周期日志
     */
    public void save(LoanLifeToken loanLifeToken) {
        super.apply(() -> {
            loanLifeToken.setCreatedAt(LocalDateTime.now());
            loanLifeToken.setUpdatedAt(LocalDateTime.now());
            int row = apiLoanLifeTokenMapper.save(loanLifeToken);
            ValidateUtil.checkArgument(row > 0, "保存交易生命周期日志失败");
        });
    }

    /**
     * 更新交易生命周期日志
     *
     * @param loanLifeToken 交易生命周期日志
     */
    public void update(LoanLifeToken loanLifeToken) {
        super.apply(() -> {
            loanLifeToken.setUpdatedAt(LocalDateTime.now());
            final int row = apiLoanLifeTokenMapper.updateByPrimaryKey(loanLifeToken);
            ValidateUtil.checkArgument(row > 0, "更新交易生命周期日志失败");
        });
    }

    /**
     * 按渠道和业务场景查询交易生命周期日志-当日最近一条
     *
     * @param channel   渠道
     * @param bizCode   业务场景
     * @param bizSerial 业务流水号
     * @return 交易生命周期日志
     */
    public LoanLifeToken findTodayLastByChannelAndBizCodeAndBizSerial(String channel, String bizCode, String bizSerial) {
        return super.apply(() -> {
            Condition<LoanLifeToken> condition = new Condition<>(LoanLifeToken.class);
            condition.and()
                    .andEqual(LoanLifeToken::getChannel, channel)
                    .andEqual(LoanLifeToken::getBizCode, bizCode)
                    .andEqual(LoanLifeToken::getBizSerial, bizSerial)
                    .andGreaterThanEqual(LoanLifeToken::getStartTime, DateUtil.getStartOfDay())
            ;
            final List<LoanLifeToken> loanLifeTokenList = apiLoanLifeTokenMapper.findAllByConditionHints(condition, new Hints<LoanLifeToken>().addSort(LoanLifeToken::getUpdatedAt, Direction.DESC));
            return super.findFirst(loanLifeTokenList);
        });
    }

    /**
     * 按渠道和业务场景查询交易生命周期日志-当日最近一条
     *
     * @param channel 渠道
     * @param bizCode 业务场景
     * @param uid     用户id
     * @return 交易生命周期日志
     */
    public LoanLifeToken findTodayLastByChannelAndBizCodeAndUid(String channel, String bizCode, String uid) {
        return super.apply(() -> {
            Condition<LoanLifeToken> condition = new Condition<>(LoanLifeToken.class);
            condition.and()
                    .andEqual(LoanLifeToken::getChannel, channel)
                    .andEqual(LoanLifeToken::getBizCode, bizCode)
                    .andEqual(LoanLifeToken::getUid, uid)
                    .andGreaterThanEqual(LoanLifeToken::getStartTime, DateUtil.getStartOfDay())
            ;
            final List<LoanLifeToken> loanLifeTokenList = apiLoanLifeTokenMapper.findAllByConditionHints(condition, new Hints<LoanLifeToken>().addSort(LoanLifeToken::getUpdatedAt, Direction.DESC));
            return super.findFirst(loanLifeTokenList);
        });
    }

}
