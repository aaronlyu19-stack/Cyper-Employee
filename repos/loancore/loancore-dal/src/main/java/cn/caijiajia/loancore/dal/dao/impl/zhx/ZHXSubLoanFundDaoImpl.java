package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.loancore.common.req.fund.FundSubLoanInfoQueryReq;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.ILoanFundDao;
import cn.caijiajia.loancore.dal.dao.ISubLoanFundDao;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsSubLoanFundMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubLoanFundPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author zfl
 * @date 2025/3/19 20:58
 */
@Component
public class ZHXSubLoanFundDaoImpl extends CommonBaseMapper<ZHXClsSubLoanFundMapper, ClsSubLoanFundPo> implements ISubLoanFundDao {

    @Autowired
    private ZHXClsSubLoanFundMapper mapper;

    /**
     * 保存
     *
     * @param po 中禾信订单
     */
    public void save(ClsSubLoanFundPo po) {
        if (Objects.isNull(po)) {
            return;
        }
        saveOrUpdate(po);
    }

    /**
     * 保存
     *
     * @param pos 中禾信订单
     */
    public void save(List<ClsSubLoanFundPo> pos) {
        if (CollectionUtils.isEmpty(pos)) {
            return;
        }
        saveOrUpdate(pos);
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param uid       用户id
     * @param subBillNos 订单号
     * @return 中禾信订单
     */
    public List<ClsSubLoanFundPo> findSubLoanFundPosBySubBillNos(String uid, List<String> subBillNos) {
        ExceptionUtils.checkNotEmpty(subBillNos, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanFundPoListBySubBillNo subBillNo empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanListByBillNos uid empty");
        Condition<ClsSubLoanFundPo> condition = new Condition<>(ClsSubLoanFundPo.class);
        condition.and().andEqual(ClsSubLoanFundPo::getUid, uid)
                .andIn(ClsSubLoanFundPo::getSubBillNo, subBillNos);
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据subBillNo查询资方订单
     *
     * @param uid       用户id
     * @param subBillNo 订单号
     * @return 中禾信订单
     */
    public ClsSubLoanFundPo findSubLoanFundPoBySubBillNo(String uid, String subBillNo) {
        ExceptionUtils.checkNotEmpty(subBillNo, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanFundPoBySubBillNo subBillNo empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanFundPoBySubBillNo uid empty");
        Condition<ClsSubLoanFundPo> condition = new Condition<>(ClsSubLoanFundPo.class);
        condition.and().andEqual(ClsSubLoanFundPo::getUid, uid).andEqual(ClsSubLoanFundPo::getSubBillNo, subBillNo);
        return mapper.findOne(condition);
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param uid         用户id
     * @param mainBillNos 订单号
     * @return 中禾信订单
     */
    public List<ClsSubLoanFundPo> findSubLoanFundPoListByMainBillNo(String uid, List<String> mainBillNos) {
        ExceptionUtils.checkNotEmpty(mainBillNos, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanListByBillNos mainBillNos empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanFundPoListByMainBillNo uid empty");
        Condition<ClsSubLoanFundPo> condition = new Condition<>(ClsSubLoanFundPo.class);
        condition.and().andEqual(ClsSubLoanFundPo::getUid, uid)
                .andIn(ClsSubLoanFundPo::getMainBillNo, mainBillNos);
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据subBillNo查询资方订单
     *
     * @param uid        用户id
     * @param mainBillNo 订单号
     * @return 中禾信订单
     */
    public List<ClsSubLoanFundPo> findSubLoanFundPoListByMainBillNo(String uid, String mainBillNo) {
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanFundPoListByMainBillNo uid empty");
        ExceptionUtils.checkNotEmpty(mainBillNo, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanFundPoListByMainBillNo mainBillNo empty");
        Condition<ClsSubLoanFundPo> condition = new Condition<>(ClsSubLoanFundPo.class);
        condition.and().andEqual(ClsSubLoanFundPo::getUid, uid).andEqual(ClsSubLoanFundPo::getMainBillNo, mainBillNo);
        return mapper.findAllByCondition(condition);
    }


    /**
     * 根据subBillNo查询资方订单
     *
     * @param req 资方订单查询参数
     * @return 中禾信订单
     */
    public List<ClsSubLoanFundPo> findSubLoanFundPoList(FundSubLoanInfoQueryReq req) {
        ExceptionUtils.checkNotNull(req, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanFundPoList req empty");
        ExceptionUtils.checkNotNull(req.getUid(), ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanFundPoList uid empty");
        ExceptionUtils.checkNotNull(req.getMainBillNo(), ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanFundPoList mainBillNo empty");
        Condition<ClsSubLoanFundPo> condition = new Condition<>(ClsSubLoanFundPo.class);
        QueryCondition<ClsSubLoanFundPo> and = condition.and();
        and.andEqual(ClsSubLoanFundPo::getUid, req.getUid())
                .andIn(ClsSubLoanFundPo::getMainBillNo, req.getMainBillNo());
        if(CollectionUtils.isNotEmpty(req.getGuaranteeCompanyCode())){
            and.andIn(ClsSubLoanFundPo::getGuaranteeCompanyCode, req.getGuaranteeCompanyCode());
        }
        return mapper.findAllByCondition(condition);
    }



    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}