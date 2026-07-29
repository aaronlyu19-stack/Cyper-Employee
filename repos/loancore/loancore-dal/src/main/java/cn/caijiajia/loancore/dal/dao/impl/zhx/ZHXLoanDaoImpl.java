package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.dal.dao.ILoanDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsLoanMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * 中禾信对客订单实现
 *
 * @author zfl
 * @date 2025/3/19 20:53
 */
@Component
public class ZHXLoanDaoImpl extends CommonBaseMapper<ZHXClsLoanMapper, ClsLoanPo> implements ILoanDao {

    @Autowired
    private ZHXClsLoanMapper clsLoanMapper;

    @Override
    public void save(LoanDO loan) {
        final ClsLoanPo clsLoanPo = LoanConvert.INSTANCE.convertLoanPo(loan);

        super.saveOrUpdate(clsLoanPo);
    }

    @Override
    public void saveAll(List<LoanDO> loanList) {
        final List<ClsLoanPo> clsLoanPoList = LoanConvert.INSTANCE.convertLoanPoList(loanList);
        saveOrUpdate(clsLoanPoList);
    }

    @Override
    public void saveWithNull(LoanDO loan) {
        final ClsLoanPo clsLoanPo = LoanConvert.INSTANCE.convertLoanPo(loan);
        super.saveOrUpdateWithNull(clsLoanPo);
    }

    @Override
    public List<LoanDO> findLoanList(String uid) {
        Condition<ClsLoanPo> condition = new Condition<>(ClsLoanPo.class);
        condition.and()
                .andEqual(ClsLoanPo::getUid, uid)
        ;
        final List<ClsLoanPo> clsLoanPoList = clsLoanMapper.findAllByCondition(condition);
        return LoanConvert.INSTANCE.convertLoan(clsLoanPoList);
    }

    @Override
    public LoanDO findLoan(String uid, String billNo) {
        Condition<ClsLoanPo> condition = new Condition<>(ClsLoanPo.class);
        condition.and()
                .andEqual(ClsLoanPo::getUid, uid)
                .andEqual(ClsLoanPo::getBillNo, billNo)
        ;
        final List<ClsLoanPo> clsLoanPoList = clsLoanMapper.findAllByCondition(condition);
        final ClsLoanPo clsLoanPo = super.findFirst(clsLoanPoList);
        return LoanConvert.INSTANCE.convertLoan(clsLoanPo);
    }

    @Override
    public LoanDO findLoanById(String uid, Long id) {
        Condition<ClsLoanPo> condition = new Condition<>(ClsLoanPo.class);
        condition.and()
                .andEqual(ClsLoanPo::getUid, uid)
                .andEqual(ClsLoanPo::getId, id)
        ;
        final List<ClsLoanPo> clsLoanPoList = clsLoanMapper.findAllByCondition(condition);
        final ClsLoanPo clsLoanPo = super.findFirst(clsLoanPoList);
        return LoanConvert.INSTANCE.convertLoan(clsLoanPo);
    }

    @Override
    public List<LoanDO> findLoanList(String uid, String loanAcctNo, List<LoanStatus> loanStatusList) {
        Condition<ClsLoanPo> condition = new Condition<>(ClsLoanPo.class);
        condition.and()
                .andEqual(ClsLoanPo::getUid, uid)
                .andEqual(ClsLoanPo::getAccountNo, loanAcctNo)
                .andIn(ClsLoanPo::getLoanStatus, loanStatusList)
        ;
        final List<ClsLoanPo> clsLoanPoList = clsLoanMapper.findAllByCondition(condition);
        return LoanConvert.INSTANCE.convertLoan(clsLoanPoList);
    }

    @Override
    public List<LoanDO> findLoanList(String uid, List<String> billNoList) {
        Condition<ClsLoanPo> condition = new Condition<>(ClsLoanPo.class);
        condition.and()
                .andEqual(ClsLoanPo::getUid, uid)
                .andIn(ClsLoanPo::getBillNo, billNoList)
        ;
        final List<ClsLoanPo> clsLoanPoList = clsLoanMapper.findAllByCondition(condition);
        return LoanConvert.INSTANCE.convertLoan(clsLoanPoList);
    }

    @Override
    public List<LoanDO> findAll(String uid, List<String> billNos, List<LoanStatus> statuses, String exBizOrderId) {
        Condition<ClsLoanPo> condition = new Condition<>(ClsLoanPo.class);
        condition.and()
                .andEqual(ClsLoanPo::getUid, uid);
        if (CollectionUtils.isNotEmpty(billNos)){
            condition.and().andIn(ClsLoanPo::getBillNo, billNos);
        }
        if (CollectionUtils.isNotEmpty(statuses)){
            condition.and().andIn(ClsLoanPo::getLoanStatus, statuses);
        }
        if (StringUtils.isNoneBlank(exBizOrderId)){
            condition.and().andEqual(ClsLoanPo::getExBizOrderId, exBizOrderId);
        }
        final List<ClsLoanPo> clsLoanPoList = clsLoanMapper.findAllByCondition(condition);
        return LoanConvert.INSTANCE.convertLoan(clsLoanPoList);
    }

    @Override
    public LoanDO findLoanByUidAndExtBizOrderId(String uid, String extBizOrderId) {
        Condition<ClsLoanPo> condition = new Condition<>(ClsLoanPo.class);
        condition.and()
                .andEqual(ClsLoanPo::getUid, uid)
                .andEqual(ClsLoanPo::getExBizOrderId, extBizOrderId)
        ;
        final List<ClsLoanPo> clsLoanPoList = clsLoanMapper.findAllByCondition(condition);
        final ClsLoanPo clsLoanPo = super.findFirst(clsLoanPoList);
        return LoanConvert.INSTANCE.convertLoan(clsLoanPo);
    }

    @Override
    public List<LoanDO> findLoanByUidAndLoanAcctNo(String uid, String loanAcctNo) {
        Condition<ClsLoanPo> condition = new Condition<>(ClsLoanPo.class);
        condition.and()
                .andEqual(ClsLoanPo::getUid, uid)
                .andEqual(ClsLoanPo::getAccountNo, loanAcctNo)
        ;
        final List<ClsLoanPo> clsLoanPoList = clsLoanMapper.findAllByCondition(condition);
        return LoanConvert.INSTANCE.convertLoan(clsLoanPoList);
    }

    @Override
    public PaginationResp<LoanDO> findAllByPage(String uid, Integer pageNo, Integer pageSize) {
        throw new UnsupportedOperationException("中禾信分页查询放款借据不支持-findAllByPage");
    }

    /**
     * 保存
     *
     * @param clsLoanPo 中禾信订单
     */
    public void save(ClsLoanPo clsLoanPo) {
        if (Objects.isNull(clsLoanPo)) {
            return;
        }
        saveOrUpdate(clsLoanPo);
    }

    /**
     * 保存
     *
     * @param clsLoanPos 中禾信订单
     */
    public void save(List<ClsLoanPo> clsLoanPos) {
        if (CollectionUtils.isEmpty(clsLoanPos)) {
            return;
        }
        saveOrUpdate(clsLoanPos);
    }

    /**
     * 根据billNo查询订单
     *
     * @param uid     用户id
     * @param billNos 订单号
     * @return 中禾信订单
     */
    public List<ClsLoanPo> findLoanListByBillNos(String uid, List<String> billNos) {
        ExceptionUtils.checkNotEmpty(billNos, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "查询订单 billNos empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "查询订单 uid empty");
        Condition<ClsLoanPo> condition = new Condition<>(ClsLoanPo.class);
        condition.and().andEqual(ClsLoanPo::getUid, uid)
                .andIn(ClsLoanPo::getBillNo, billNos);
        return clsLoanMapper.findAllByCondition(condition);
    }

    /**
     * 根据billNo查询订单
     *
     * @param uid     用户id
     * @return 中禾信订单
     */
    public List<ClsLoanPo> findLoanListByUid(String uid) {
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "查询订单 uid empty");
        Condition<ClsLoanPo> condition = new Condition<>(ClsLoanPo.class);
        condition.and().andEqual(ClsLoanPo::getUid, uid);
        return clsLoanMapper.findAllByCondition(condition);
    }


    /**
     * 根据billNo查询订单
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 中禾信订单
     */
    public ClsLoanPo findLoanByBillNo(String uid, String billNo) {
        ExceptionUtils.checkNotEmpty(billNo, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "查询订单 billNo empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "查询订单 uid empty");
        Condition<ClsLoanPo> condition = new Condition<>(ClsLoanPo.class);
        condition.and().andEqual(ClsLoanPo::getUid, uid).andEqual(ClsLoanPo::getBillNo, billNo);
        return clsLoanMapper.findOne(condition);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}
