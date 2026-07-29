package cn.caijiajia.loancore.dal.dao.impl.standard.specifications;

import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanTagEntity;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;

/**
 * loan_tag表查询条件
 *
 * @author: wuqingwu
 * @create: 2025/07/19 17:08
 */
public class LoanTagSpecifications {
    /**
     * uid 条件查询
     * @param uid 用户标识
     * @return spec
     */
    public static Specification<ClsLoanTagEntity> uid(String uid) {
        return (root, query, cb) ->
                StringUtils.isNotBlank(uid) ? cb.equal(root.get("uid"), uid) : null;
    }

    /**
     * handleTagType 条件查询
     * @param handleTagType 用户标识
     * @return spec
     */
    public static Specification<ClsLoanTagEntity> handleTagType(String handleTagType) {
        return (root, query, cb) ->
                StringUtils.isNotBlank(handleTagType) ? cb.equal(root.get("handleTagType"), handleTagType) : null;
    }

    /**
     * writeOffTagType 条件查询
     * @param writeOffTagType 用户标识
     * @return spec
     */
    public static Specification<ClsLoanTagEntity> writeOffTagType(String writeOffTagType) {
        return (root, query, cb) ->
                StringUtils.isNotBlank(writeOffTagType) ? cb.equal(root.get("writeOffTagType"), writeOffTagType) : null;
    }
}
