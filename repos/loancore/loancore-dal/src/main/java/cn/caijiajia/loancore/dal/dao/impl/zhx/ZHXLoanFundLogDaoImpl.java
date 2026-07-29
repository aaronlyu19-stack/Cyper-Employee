package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.ILoanFundLogDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanFundLogConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsLoanFundLogMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanFundLogPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanFundPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * 中禾信资金订单日志存储层实现
 *
 * @author zfl
 * @date 2025/3/19 20:56
 */
@Component
public class ZHXLoanFundLogDaoImpl extends CommonBaseMapper<ZHXClsLoanFundLogMapper, ClsLoanFundLogPo> implements ILoanFundLogDao {

    @Autowired
    private ZHXClsLoanFundLogMapper mapper;

    /**
     * 保存中禾信资金订单日志
     *
     * @param clsLoanFundLogPo 中禾信资金订单日志
     */
    public void save(ClsLoanFundLogPo clsLoanFundLogPo) {
        if (Objects.isNull(clsLoanFundLogPo)) {
            return;
        }
        saveOrUpdate(clsLoanFundLogPo);
    }

    /**
     * 保存中禾信资金订单日志
     *
     * @param clsLoanFundLogPos 中禾信资金订单日志
     */
    public void save(List<ClsLoanFundLogPo> clsLoanFundLogPos) {
        if (CollectionUtils.isEmpty(clsLoanFundLogPos)) {
            return;
        }
        saveOrUpdate(clsLoanFundLogPos);
    }

    /**
     * 根据billNo查询资方订单log
     *
     * @param uid     用户id
     * @param billNos 订单号
     * @return 中禾信订单
     */
    public List<ClsLoanFundLogPo> findLoanFundLogPoListByBillNos(String uid, List<String> billNos) {
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanFundLogPoListByBillNos uid empty");
        ExceptionUtils.checkNotEmpty(billNos, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanFundLogPoListByBillNos billNos empty");
        Condition<ClsLoanFundLogPo> condition = new Condition<>(ClsLoanFundPo.class);
        condition.and().andEqual(ClsLoanFundLogPo::getUid, uid)
                .andIn(ClsLoanFundLogPo::getBillNo, billNos);
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据billNo查询资方订单log
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 中禾信订单
     */
    public ClsLoanFundLogPo findLoanFundLogPoByBillNo(String uid, String billNo) {
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanFundLogPoListByBillNo uid empty");
        ExceptionUtils.checkNotEmpty(billNo, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanFundLogPoListByBillNo billNo empty");
        Condition<ClsLoanFundLogPo> condition = new Condition<>(ClsLoanFundLogPo.class);
        condition.and().andEqual(ClsLoanFundLogPo::getUid, uid)
                .andEqual(ClsLoanFundLogPo::getBillNo, billNo);
        return mapper.findOne(condition);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(LoanFundLogDO loanFundLogDO) {
        final ClsLoanFundLogPo clsLoanFundLogPo = LoanFundLogConvert.INSTANCE.convertLoanFundLog(loanFundLogDO);
        this.save(clsLoanFundLogPo);
    }

    @Override
    public void saveAll(List<LoanFundLogDO> loanFundLogDOList) {
        final List<ClsLoanFundLogPo> clsLoanFundLogPos = LoanFundLogConvert.INSTANCE.convertLoanFundLogList(loanFundLogDOList);
        this.save(clsLoanFundLogPos);
    }

    @Override
    public List<LoanFundLogDO> findByUid(String uid) {
        Condition<ClsLoanFundLogPo> condition = new Condition<>(ClsLoanFundLogPo.class);
        condition.and().andEqual(ClsLoanFundLogPo::getUid, uid);
        List<ClsLoanFundLogPo> orderFundPos = mapper.findAllByCondition(condition);
        return LoanFundLogConvert.INSTANCE.convertLoanFundLogDomainList(orderFundPos);
    }

    @Override
    public List<LoanFundLogDO> findByUid(String uid, String adjustId) {
        Condition<ClsLoanFundLogPo> condition = new Condition<>(ClsLoanFundLogPo.class);
        condition.and()
                .andEqual(ClsLoanFundLogPo::getAdjustId, adjustId)
                .andEqual(ClsLoanFundLogPo::getUid, uid);
        List<ClsLoanFundLogPo> orderFundPos = mapper.findAllByCondition(condition);
        return LoanFundLogConvert.INSTANCE.convertLoanFundLogDomainList(orderFundPos);
    }

    @Override
    public List<LoanFundLogDO> findLoanLogList(String uid, String adjustId) {
        Condition<ClsLoanFundLogPo> condition = new Condition<>(ClsLoanFundLogPo.class);
        condition.and()
                .andEqual(ClsLoanFundLogPo::getAdjustId, adjustId)
                .andEqual(ClsLoanFundLogPo::getUid, uid)
        ;
        final List<ClsLoanFundLogPo> clsLoanLogPoList = baseMapper.findAllByCondition(condition);
        return LoanFundLogConvert.INSTANCE.convertLoanFundLogDomainList(clsLoanLogPoList);
    }
}
