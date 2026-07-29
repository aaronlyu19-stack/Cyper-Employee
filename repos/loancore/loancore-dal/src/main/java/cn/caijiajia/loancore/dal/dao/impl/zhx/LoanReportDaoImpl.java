package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.loancore.dal.dao.ILoanReportDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanReportDo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanReportConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.LoanReportMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.LoanReportPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;


/**
 * 中禾信上报订单查询
 *
 * @author zfl
 * @date 2025/4/10 15:51
 */
@Component
public class LoanReportDaoImpl extends CommonBaseMapper<LoanReportMapper, LoanReportPo> implements ILoanReportDao {

    @Autowired
    private LoanReportMapper mapper;

    @Override
    public void save(LoanReportDo loanReportDo) {
        if (Objects.isNull(loanReportDo)) {
            return;
        }
        LoanReportPo loanReportPo = LoanReportConvert.INSTANCE.convertLoanReportPo(loanReportDo);
        saveOrUpdate(loanReportPo);
    }

    @Override
    public void save(List<LoanReportDo> loanReportDos) {
        if (CollectionUtils.isNotEmpty(loanReportDos)) {
            return;
        }
        List<LoanReportPo> loanReportPos = LoanReportConvert.INSTANCE.convertLoanReportPo(loanReportDos);
        saveOrUpdate(loanReportPos);
    }

    @Override
    public List<LoanReportDo> findLoanReportDo(List<String> billNos) {
        if (CollectionUtils.isEmpty(billNos)) {
            return null;
        }
        Condition<LoanReportPo> condition = new Condition<>(LoanReportPo.class);
        condition.and().andIn(LoanReportPo::getBillNo, billNos);
        List<LoanReportPo> pos = mapper.findAllByCondition(condition);
        return LoanReportConvert.INSTANCE.convertLoanReportDo(pos);
    }

    @Override
    public LoanReportDo findLoanReportDo(String billNo) {
        if (StringUtils.isEmpty(billNo)) {
            return null;
        }
        Condition<LoanReportPo> condition = new Condition<>(LoanReportPo.class);
        condition.and().andEqual(LoanReportPo::getBillNo, billNo);
        LoanReportPo po = mapper.findOne(condition);
        return LoanReportConvert.INSTANCE.convertLoanReportDo(po);
    }

    @Override
    public List<LoanReportDo> findLoanReportDoByUid(String uid) {
        if (StringUtils.isEmpty(uid)) {
            return null;
        }
        Condition<LoanReportPo> condition = new Condition<>(LoanReportPo.class);
        condition.and().andEqual(LoanReportPo::getUid, uid);
        List<LoanReportPo> pos = mapper.findAllByCondition(condition);
        return LoanReportConvert.INSTANCE.convertLoanReportDo(pos);
    }

    @Override
    public List<LoanReportDo> findLoanReportDo(String uid, List<String> billNos) {
        if (StringUtils.isEmpty(uid)) {
            return null;
        }
        Condition<LoanReportPo> condition = new Condition<>(LoanReportPo.class);
        QueryCondition<LoanReportPo> and = condition.and();
        and.andEqual(LoanReportPo::getUid, uid);
        if (CollectionUtils.isNotEmpty(billNos)) {
            and.andIn(LoanReportPo::getBillNo, billNos);
        }
        List<LoanReportPo> pos = mapper.findAllByCondition(condition);
        return LoanReportConvert.INSTANCE.convertLoanReportDo(pos);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

}
