package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.ILoanFundDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanFundDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanFundConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsLoanFundMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanFundPo;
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
public class ZHXLoanFundDaoImpl extends CommonBaseMapper<ZHXClsLoanFundMapper, ClsLoanFundPo> implements ILoanFundDao {

    @Autowired
    private ZHXClsLoanFundMapper clsLoanFundMapper;

    /**
     * 保存
     *
     * @param clsLoanFundPo 中禾信订单
     */
    public void save(ClsLoanFundPo clsLoanFundPo) {
        if (Objects.isNull(clsLoanFundPo)) {
            return;
        }
        saveOrUpdate(clsLoanFundPo);
    }

    /**
     * 保存
     *
     * @param clsLoanFundPos 中禾信订单
     */
    public void save(List<ClsLoanFundPo> clsLoanFundPos) {
        if (CollectionUtils.isEmpty(clsLoanFundPos)) {
            return;
        }
        saveOrUpdate(clsLoanFundPos);
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param uid     用户id
     * @param billNos 订单号
     * @return 中禾信订单
     */
    public List<ClsLoanFundPo> findLoanFundPoListByBillNos(String uid, List<String> billNos) {
        ExceptionUtils.checkNotEmpty(billNos, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanFundPoListByBillNos billNos empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanFundPoListByBillNos uid empty");
        Condition<ClsLoanFundPo> condition = new Condition<>(ClsLoanFundPo.class);
        condition.and().andEqual(ClsLoanFundPo::getUid, uid)
                .andIn(ClsLoanFundPo::getBillNo, billNos);
        return clsLoanFundMapper.findAllByCondition(condition);
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 中禾信订单
     */
    public ClsLoanFundPo findLoanFundPoByBillNo(String uid, String billNo) {
        ExceptionUtils.checkNotEmpty(billNo, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanFundPoByBillNo billNo empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanFundPoByBillNo uid empty");
        Condition<ClsLoanFundPo> condition = new Condition<>(ClsLoanFundPo.class);
        condition.and().andEqual(ClsLoanFundPo::getUid, uid).andEqual(ClsLoanFundPo::getBillNo, billNo);
        return clsLoanFundMapper.findOne(condition);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public LoanFundDO findLoanFund(String uid, String billNo) {
        final ClsLoanFundPo loanFundPo = this.findLoanFundPoByBillNo(uid, billNo);
        return LoanFundConvert.INSTANCE.convertLoanFundDomain(loanFundPo);
    }

    @Override
    public void save(LoanFundDO loanFundDO) {
        final ClsLoanFundPo clsLoanFundPo = LoanFundConvert.INSTANCE.convertLoanFund(loanFundDO);
        this.save(clsLoanFundPo);
    }

    @Override
    public void saveAll(List<LoanFundDO> loanFundDOList) {
        final List<ClsLoanFundPo> clsLoanFundPoList = LoanFundConvert.INSTANCE.convertLoanFundList(loanFundDOList);
        this.save(clsLoanFundPoList);
    }

    @Override
    public List<LoanFundDO> findLoanList(String uid, List<String> billNoList) {
        final List<ClsLoanFundPo> clsLoanFundPoList = this.findLoanFundPoListByBillNos(uid, billNoList);
        return LoanFundConvert.INSTANCE.convertLoanFundDomainList(clsLoanFundPoList);
    }

    public List<LoanFundDO> findByUid(String uid) {
        Condition<ClsLoanFundPo> condition = new Condition<>(ClsLoanFundPo.class);
        condition.and().andEqual(ClsLoanFundPo::getUid, uid);
        List<ClsLoanFundPo> orderFundPos = clsLoanFundMapper.findAllByCondition(condition);
        return LoanFundConvert.INSTANCE.convertLoanFundDomainList(orderFundPos);
    }
}
