package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.ILoanLogDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanLogConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsLoanLogMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanLogPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author zfl
 * @date 2025/3/19 20:57
 */
@Component
public class ZHXLoanLogDaoImpl extends CommonBaseMapper<ZHXClsLoanLogMapper, ClsLoanLogPo> implements ILoanLogDao {
    @Autowired
    private ZHXClsLoanLogMapper clsLoanLogMapper;

    @Override
    public void save(LoanLogDO loanLog) {
        final ClsLoanLogPo clsLoanLogPo = LoanLogConvert.INSTANCE.convertLoanLog(loanLog);
        super.saveOrUpdate(clsLoanLogPo);
    }

    @Override
    public void saveAll(List<LoanLogDO> loanLogList) {
        final List<ClsLoanLogPo> clsLoanLogPoList = LoanLogConvert.INSTANCE.convertLoanLogList(loanLogList);
        super.saveOrUpdate(clsLoanLogPoList);
    }

    @Override
    public List<LoanLogDO> findLoanLogList(String uid) {
        Condition<ClsLoanLogPo> condition = new Condition<>(ClsLoanLogPo.class);
        condition.and()
                .andEqual(ClsLoanLogPo::getUid, uid)
        ;
        final List<ClsLoanLogPo> clsLoanLogPoList = baseMapper.findAllByCondition(condition);
        return LoanLogConvert.INSTANCE.convertLoanLogDomainList(clsLoanLogPoList);
    }

    @Override
    public List<LoanLogDO> findLoanLogList(String uid, String adjustId) {
        Condition<ClsLoanLogPo> condition = new Condition<>(ClsLoanLogPo.class);
        condition.and()
                .andEqual(ClsLoanLogPo::getAdjustId, adjustId)
                .andEqual(ClsLoanLogPo::getUid, uid)
        ;
        final List<ClsLoanLogPo> clsLoanLogPoList = baseMapper.findAllByCondition(condition);
        return LoanLogConvert.INSTANCE.convertLoanLogDomainList(clsLoanLogPoList);
    }

    @Override
    public LoanLogDO findLoanLog(String uid, String billNo) {
        Condition<ClsLoanLogPo> condition = new Condition<>(ClsLoanLogPo.class);
        condition.and()
                .andEqual(ClsLoanLogPo::getUid, uid)
                .andEqual(ClsLoanLogPo::getBillNo, billNo)
        ;
        final List<ClsLoanLogPo> clsLoanLogPoList = baseMapper.findAllByCondition(condition);
        final ClsLoanLogPo loanLogPo = super.findFirst(clsLoanLogPoList);
        return LoanLogConvert.INSTANCE.convertLoanLogDomain(loanLogPo);
    }


    /**
     * 保存
     *
     * @param clsLoanLogPo 中禾信订单
     */
    public void save(ClsLoanLogPo clsLoanLogPo) {
        if (Objects.isNull(clsLoanLogPo)) {
            return;
        }
        saveOrUpdate(clsLoanLogPo);
    }

    /**
     * 保存
     *
     * @param clsLoanLogPos 中禾信订单
     */
    public void save(List<ClsLoanLogPo> clsLoanLogPos) {
        if (CollectionUtils.isEmpty(clsLoanLogPos)) {
            return;
        }
        saveOrUpdate(clsLoanLogPos);
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param uid     用户id
     * @param billNos 订单号
     * @return 中禾信订单
     */
    public List<ClsLoanLogPo> findLoanFundPoListByBillNos(String uid, List<String> billNos) {
        ExceptionUtils.checkNotEmpty(billNos, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanFundPoListByBillNos billNos empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanFundPoListByBillNos uid empty");
        Condition<ClsLoanLogPo> condition = new Condition<>(ClsLoanLogPo.class);
        condition.and().andEqual(ClsLoanLogPo::getUid, uid)
                .andIn(ClsLoanLogPo::getBillNo, billNos);
        return clsLoanLogMapper.findAllByCondition(condition);
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 中禾信订单
     */
    @Override
    public LoanLogDO findLoanLog(String uid, String billNo, String adjustId) {
        ExceptionUtils.checkNotEmpty(billNo, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanFundPoListByBillNo billNo empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanFundPoListByBillNo uid empty");
        Condition<ClsLoanLogPo> condition = new Condition<>(ClsLoanLogPo.class);
        condition.and().andEqual(ClsLoanLogPo::getUid, uid).andEqual(ClsLoanLogPo::getBillNo, billNo).andEqual(ClsLoanLogPo::getAdjustId,adjustId);
        ClsLoanLogPo loanLogPo = clsLoanLogMapper.findOne(condition);
        return LoanConvert.INSTANCE.convertLoanLog(loanLogPo);
    }

    /**
     * 根据billNo和adjustId查询借据日志
     *
     * @param uid      用户id
     * @param billNo   订单号
     * @param adjustId 调整ID
     * @return 借据日志
     */
    public ClsLoanLogPo findLoanLogByBillNoAndAdjustId(String uid, String billNo, String adjustId) {
        ExceptionUtils.checkNotEmpty(billNo, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanLogByBillNoAndAdjustId billNo empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanLogByBillNoAndAdjustId uid empty");
        Condition<ClsLoanLogPo> condition = new Condition<>(ClsLoanLogPo.class);
        condition.and().andEqual(ClsLoanLogPo::getUid, uid).andEqual(ClsLoanLogPo::getBillNo, billNo).andEqual(ClsLoanLogPo::getAdjustId, adjustId);
        return clsLoanLogMapper.findOne(condition);
    }

    /**
     * 根据billNo和adjustId查询借据日志
     *
     * @param uid      用户id
     * @param billNo   订单号
     * @param logUnionId logUnionId
     * @return 借据日志
     */
    public ClsLoanLogPo findLoanLogByLogUnionId(String uid, String logUnionId) {
        ExceptionUtils.checkNotEmpty(logUnionId, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanLogByLogUnionId logUnionId empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanLogByBillNoAndAdjustId uid empty");
        Condition<ClsLoanLogPo> condition = new Condition<>(ClsLoanLogPo.class);
        condition.and().andEqual(ClsLoanLogPo::getUid, uid).andEqual(ClsLoanLogPo::getLogUnionId, logUnionId);
        return clsLoanLogMapper.findOne(condition);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}

