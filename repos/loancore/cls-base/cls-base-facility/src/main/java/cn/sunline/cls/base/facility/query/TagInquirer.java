package cn.sunline.cls.base.facility.query;

import cn.sunline.cls.infrastructure.shared.model.ClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.ClsTermTag;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.QClsTermTag;
import cn.sunline.cls.param.enums.TagType;
import com.google.common.collect.Lists;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 标签类通用查询
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/9/13
 */
@Component
public class TagInquirer {

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    QClsLoanTag qClsLoanTag = QClsLoanTag.clsLoanTag;
    QClsTermTag qClsTermTag = QClsTermTag.clsTermTag;

    /**
     * 查询订单处置标
     *
     * @param billNo
     * @return
     */
    public ClsLoanTag queryLoanHandleTag(String billNo, TagType tagType) {
        final List<ClsLoanTag> clsLoanTags = new JPAQueryFactory(em)
                .selectFrom(qClsLoanTag).
                where(qClsLoanTag.billNo.eq(billNo),
                        qClsLoanTag.handleTagType.eq(tagType.name()))
                .orderBy(qClsLoanTag.updatedAt.desc())
                .fetch();
        return CollectionUtils.isNotEmpty(clsLoanTags) ? clsLoanTags.get(0) : null;
    }

    /**
     * 查询订单过程标
     *
     * @param billNo
     * @return
     */
    public ClsLoanTag queryLoanProcessTag(String billNo, TagType tagType) {
        final List<ClsLoanTag> clsLoanTags = new JPAQueryFactory(em)
                .selectFrom(qClsLoanTag).
                where(qClsLoanTag.billNo.eq(billNo),
                        qClsLoanTag.processTagType.eq(tagType.name()))
                .orderBy(qClsLoanTag.updatedAt.desc())
                .fetch();
        return CollectionUtils.isNotEmpty(clsLoanTags) ? clsLoanTags.get(0) : null;
    }

    /**
     * 查询订单过程标
     *
     * @param billNo
     * @return
     */
    public List<ClsLoanTag> queryLoanProcessTagList(String billNo, List<TagType> tagTypes) {
        final List<ClsLoanTag> clsLoanTags = new JPAQueryFactory(em)
                .selectFrom(qClsLoanTag).
                where(qClsLoanTag.billNo.eq(billNo),
                        qClsLoanTag.processTagType.in(tagTypes.stream().map(Enum::name).distinct().collect(Collectors.toList())))
                .orderBy(qClsLoanTag.updatedAt.desc())
                .fetch();
        return CollectionUtils.isNotEmpty(clsLoanTags) ? clsLoanTags : Lists.newArrayList();
    }

    /**
     * 查询订单处置标
     *
     * @param billNo
     * @return
     */
    public List<ClsTermTag> queryTermHandleTag(String billNo, TagType tagType) {
        return new JPAQueryFactory(em)
                .selectFrom(qClsTermTag).
                where(qClsTermTag.billNo.eq(billNo),
                        qClsTermTag.handleTagType.eq(tagType.name()))
                .orderBy(qClsTermTag.updatedAt.desc())
                .fetch();
    }

    /**
     * 查询订单过程标
     *
     * @param billNo
     * @return
     */
    public List<ClsTermTag> queryTermProcessTag(String billNo, TagType tagType) {
        return new JPAQueryFactory(em)
                .selectFrom(qClsTermTag).
                where(qClsTermTag.billNo.eq(billNo),
                        qClsTermTag.processTagType.eq(tagType.name()))
                .orderBy(qClsTermTag.updatedAt.desc())
                .fetch();
    }

    /**
     * 查询订单过程标
     *
     * @param billNo
     * @return
     */
    public List<ClsTermTag> queryTermProcessTag(String billNo, List<TagType> tagTypes) {
        return new JPAQueryFactory(em)
                .selectFrom(qClsTermTag).
                where(qClsTermTag.billNo.eq(billNo),
                        qClsTermTag.processTagType.in(tagTypes.stream().map(Enum::name).distinct().collect(Collectors.toList())))
                .orderBy(qClsTermTag.updatedAt.desc())
                .fetch();
    }
}
