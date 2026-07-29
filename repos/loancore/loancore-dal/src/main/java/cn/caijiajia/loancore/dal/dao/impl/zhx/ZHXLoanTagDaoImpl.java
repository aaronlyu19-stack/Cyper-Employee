package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.loancore.common.req.customer.CustomerLoanTagQueryReq;
import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.TagKind;
import cn.caijiajia.loancore.common.type.TagType;
import cn.caijiajia.loancore.dal.dao.ILoanTagDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanTagDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanTagConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsLoanTagMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanTagPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zfl
 * @date 2025/3/26 17:37
 */
@Component
public class ZHXLoanTagDaoImpl extends CommonBaseMapper<ZHXClsLoanTagMapper, ClsLoanTagPo> implements ILoanTagDao {
    @Autowired
    private ZHXClsLoanTagMapper mapper;

    @Override
    public void save(LoanTagDO loanTag) {
        ClsLoanTagPo po = LoanTagConvert.INSTANCE.convertLoanTag(loanTag);
        if (Objects.isNull(po)) {
            return;
        }
        saveOrUpdate(po);
    }

    @Override
    public List<LoanTagDO> findLoanTagList(String uid) {
        Condition<ClsLoanTagPo> condition = new Condition<>(ClsLoanTagPo.class);
        condition.and().andEqual(ClsLoanTagPo::getUid, uid);
        return LoanTagConvert.INSTANCE.convertLoanTagDomain(mapper.findAllByCondition(condition));
    }

    @Override
    public LoanTagDO findLoanTag(String uid, String billNo) {
        Condition<ClsLoanTagPo> condition = new Condition<>(ClsLoanTagPo.class);
        condition.and().andEqual(ClsLoanTagPo::getUid, uid).andEqual(ClsLoanTagPo::getBillNo, billNo);
        return LoanTagConvert.INSTANCE.convertLoanTagDomain(mapper.findOne(condition));
    }

    @Override
    public List<LoanTagDO> findAll(String uid, List<String> billNoList) {
        if(CollectionUtils.isEmpty(billNoList)){
            return Collections.emptyList();
        }
        Condition<ClsLoanTagPo> condition = new Condition<>(ClsLoanTagPo.class);
        condition.and().andEqual(ClsLoanTagPo::getUid, uid)
                .andIn(ClsLoanTagPo::getBillNo, billNoList);
        return LoanTagConvert.INSTANCE.convertLoanTagDomain(mapper.findAllByCondition(condition));
    }

    /**
     * 分页查询
     *
     * @param req 请求对象
     * @return 分页结果
     */
    @Override
    public PaginationResp<LoanTagDO> findLoanTagDos(CustomerLoanTagQueryReq req) {
        PaginationResp<LoanTagDO> resp = new PaginationResp<>();
        ExceptionUtils.checkNotEmpty(req.getUid(), ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanTagDos req.uid empty");

        Condition<ClsLoanTagPo> condition = new Condition<>(ClsLoanTagPo.class);
        condition.and().andEqual(ClsLoanTagPo::getUid, req.getUid());
        if (StringUtils.isNotBlank(req.getBillNo())) {
            condition.and().andEqual(ClsLoanTagPo::getBillNo, req.getBillNo());
        }
        if (StringUtils.isNotBlank(req.getHandleTagType())) {
            condition.and().andEqual(ClsLoanTagPo::getHandleTagType, req.getHandleTagType());
        }
        PageInfo<ClsLoanTagPo> pageInfo = PageHelper.startPage(req.getCurrentPage(), req.getPageSize())
                .doSelectPageInfo(() -> mapper.findAllByConditionHints(condition, new Hints<ClsLoanTagPo>().addSort(ClsLoanTagPo::getCreatedAt, Direction.DESC)));

        resp.setData(LoanTagConvert.INSTANCE.convertLoanTagDomain(pageInfo.getList()));
        resp.setCurrentPage(pageInfo.getPageNum());
        resp.setPages(pageInfo.getPages());
        resp.setPageSize(pageInfo.getPageSize());
        resp.setTotal(pageInfo.getTotal());
        return resp;
    }

    @Override
    public LoanTagDO findLoanTag(String uid, String billNo, List<TagType> tagTypes) {
        if(CollectionUtils.isEmpty(tagTypes)){
            return null;
        }
        Condition<ClsLoanTagPo> condition = new Condition<>(ClsLoanTagPo.class);
        QueryCondition<ClsLoanTagPo> and = condition.and().andEqual(ClsLoanTagPo::getUid, uid)
                .andEqual(ClsLoanTagPo::getBillNo, billNo);
        List<String> tagTypeNames = tagTypes.stream().map(TagType::name).collect(Collectors.toList());
        TagType tagType = tagTypes.get(0);
        if(TagKind.H.equals(tagType.getTagKind())){
            and.andIn(ClsLoanTagPo::getHandleTagType, tagTypeNames);
        }else if(TagKind.P.equals(tagType.getTagKind())){
            and.andIn(ClsLoanTagPo::getProcessTagType, tagTypeNames);
        }else if(TagKind.O.equals(tagType.getTagKind())){
            and.andIn(ClsLoanTagPo::getObtainedTagType, tagTypeNames);
        }else if(TagKind.W.equals(tagType.getTagKind())){
            throw new UnsupportedOperationException("暂不支持");
        }
        return LoanTagConvert.INSTANCE.convertLoanTagDomain(mapper.findOne(condition));
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }


    /**
     * 保存
     *
     * @param po 中禾信订单
     */
    private void save(List<ClsLoanTagPo> po) {
        if (CollectionUtils.isEmpty(po)) {
            return;
        }
        saveOrUpdate(po);
    }
}
