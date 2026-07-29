package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.ITermExtDao;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.TermExtConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsTermExtMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermExtPo;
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
public class ZHXTermExtDaoImpl extends CommonBaseMapper<ZHXClsTermExtMapper, ClsTermExtPo> implements ITermExtDao {

    @Autowired
    private ZHXClsTermExtMapper mapper;


    @Override
    public void save(TermExtDO termExt) {
        ClsTermExtPo clsTermExtPo = TermExtConvert.INSTANCE.convertTermExt(termExt);
        super.saveOrUpdate(clsTermExtPo);
    }

    @Override
    public void saveAll(List<TermExtDO> termExtDOList) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<TermExtDO> findTermExtList(String uid) {
        Condition<ClsTermExtPo> condition = new Condition<>(ClsTermExtPo.class);
        condition.and().andEqual(ClsTermExtPo::getUid, uid);
        List<ClsTermExtPo> clsTermExtPos = baseMapper.findAllByCondition(condition);
        return TermExtConvert.INSTANCE.convertTermExtDomainList(clsTermExtPos);
    }

    @Override
    public List<TermExtDO> findTermExtList(String uid, String billNo) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<TermExtDO> findTermExtList(String uid, List<String> billNoList) {
        List<ClsTermExtPo> termExtPoList = findTermExtPoList(uid, billNoList);
        return TermExtConvert.INSTANCE.convertTermExtDomainList(termExtPoList);
    }

    @Override
    public TermExtDO findTermExt(String uid, String termId) {
        throw new UnsupportedOperationException();
    }

    /**
     * 保存
     *
     * @param po 中禾信订单
     */
    public void save(ClsTermExtPo po) {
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
    public void save(List<ClsTermExtPo> pos) {
        if (CollectionUtils.isEmpty(pos)) {
            return;
        }
        saveOrUpdate(pos);
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param uid     用户id
     * @param billNos 订单号
     * @return 中禾信订单
     */
    public List<ClsTermExtPo> findTermExtPoList(String uid, List<String> billNos) {
        ExceptionUtils.checkNotEmpty(billNos, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermExtPoList subBillNo empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermExtPoList uid empty");
        Condition<ClsTermExtPo> condition = new Condition<>(ClsTermExtPo.class);
        condition.and().andEqual(ClsTermExtPo::getUid, uid)
                .andIn(ClsTermExtPo::getBillNo, billNos);
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据subBillNo查询资方订单
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 中禾信订单
     */
    public List<ClsTermExtPo> findTermExtPoList(String uid, String billNo) {
        ExceptionUtils.checkNotEmpty(billNo, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermExtPoList billNos empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermExtPoList uid empty");
        Condition<ClsTermExtPo> condition = new Condition<>(ClsTermExtPo.class);
        condition.and().andEqual(ClsTermExtPo::getUid, uid).andEqual(ClsTermExtPo::getBillNo, billNo);
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据termId查询资方订单
     *
     * @param uid    用户id
     * @param termId 订单号
     * @return 中禾信订单
     */
    public ClsTermExtPo findTermExtPo(String uid, String termId) {
        ExceptionUtils.checkNotEmpty(termId, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermExtPo termId empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermExtPo uid empty");
        Condition<ClsTermExtPo> condition = new Condition<>(ClsTermExtPo.class);
        condition.and().andEqual(ClsTermExtPo::getUid, uid).andEqual(ClsTermExtPo::getTermId, termId);
        return mapper.findOne(condition);
    }


    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

}
