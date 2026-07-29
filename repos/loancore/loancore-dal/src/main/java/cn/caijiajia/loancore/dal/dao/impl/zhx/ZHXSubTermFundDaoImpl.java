package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.ISubTermFundDao;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsSubTermFundMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubTermFundPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author zfl
 * @date 2025/3/19 21:01
 */
@Component
public class ZHXSubTermFundDaoImpl extends CommonBaseMapper<ZHXClsSubTermFundMapper, ClsSubTermFundPo> implements ISubTermFundDao {

    @Autowired
    private ZHXClsSubTermFundMapper mapper;

    /**
     * 保存
     *
     * @param po 中禾信订单
     */
    public void save(ClsSubTermFundPo po) {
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
    public void save(List<ClsSubTermFundPo> pos) {
        if (CollectionUtils.isEmpty(pos)) {
            return;
        }
        saveOrUpdate(pos);
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param uid        用户id
     * @param subBillNos 订单号
     * @return 中禾信订单
     */
    public List<ClsSubTermFundPo> findSubTermPoListBySubBillNo(String uid, List<String> subBillNos) {
        ExceptionUtils.checkNotEmpty(subBillNos, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubTermPoListBySubBillNo subBillNo empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubTermPoListBySubBillNo uid empty");
        Condition<ClsSubTermFundPo> condition = new Condition<>(ClsSubTermFundPo.class);
        condition.and().andEqual(ClsSubTermFundPo::getUid, uid)
                .andIn(ClsSubTermFundPo::getSubBillNo, subBillNos);
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据subBillNo查询资方订单
     *
     * @param uid       用户id
     * @param subBillNo 订单号
     * @return 中禾信订单
     */
    public ClsSubTermFundPo findSubTermPoListBySubBillNo(String uid, String subBillNo) {
        ExceptionUtils.checkNotEmpty(subBillNo, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubTermPoListBySubBillNo subBillNo empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanFundPoListBySubBillNo uid empty");
        Condition<ClsSubTermFundPo> condition = new Condition<>(ClsSubTermFundPo.class);
        condition.and().andEqual(ClsSubTermFundPo::getUid, uid).andEqual(ClsSubTermFundPo::getSubBillNo, subBillNo);
        return mapper.findOne(condition);
    }

    /**
     * 根据termId查询资方订单
     *
     * @param uid       用户id
     * @param termId 订单号
     * @return 中禾信订单
     */
    public ClsSubTermFundPo findSubTermPoByTermId(String uid, String termId) {
        ExceptionUtils.checkNotEmpty(termId, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubTermPoByTermId termId empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubTermPoByTermId uid empty");
        Condition<ClsSubTermFundPo> condition = new Condition<>(ClsSubTermFundPo.class);
        condition.and().andEqual(ClsSubTermFundPo::getUid, uid).andEqual(ClsSubTermFundPo::getTermId, termId);
        return mapper.findOne(condition);
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param uid         用户id
     * @param mainBillNos 订单号
     * @return 中禾信订单
     */
    public List<ClsSubTermFundPo> findSubTermPoListByMainBillNo(String uid, List<String> mainBillNos) {
        ExceptionUtils.checkNotEmpty(mainBillNos, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanListByBillNos mainBillNos empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanFundPoListByMainBillNo uid empty");
        Condition<ClsSubTermFundPo> condition = new Condition<>(ClsSubTermFundPo.class);
        condition.and().andEqual(ClsSubTermFundPo::getUid, uid)
                .andIn(ClsSubTermFundPo::getMainBillNo, mainBillNos);
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据subBillNo查询资方订单
     *
     * @param uid        用户id
     * @param mainBillNo 订单号
     * @return 中禾信订单
     */
    public List<ClsSubTermFundPo> findSubTermPoListByMainBillNo(String uid, String mainBillNo) {
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubTermPoListByMainBillNo uid empty");
        ExceptionUtils.checkNotEmpty(mainBillNo, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubTermPoListByMainBillNo mainBillNo empty");
        Condition<ClsSubTermFundPo> condition = new Condition<>(ClsSubTermFundPo.class);
        condition.and().andEqual(ClsSubTermFundPo::getUid, uid).andEqual(ClsSubTermFundPo::getMainBillNo, mainBillNo);
        return mapper.findAllByCondition(condition);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}