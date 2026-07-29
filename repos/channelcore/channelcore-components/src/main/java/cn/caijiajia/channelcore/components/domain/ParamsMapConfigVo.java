package cn.caijiajia.channelcore.components.domain;

import cn.caijiajia.channelcore.components.common.validate.item.ValidateItem;
import com.google.common.collect.Lists;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/4/24 17:51
 */
@Data
public class ParamsMapConfigVo {

    private Long id;

    private String channel;

    private String interfaceCode;

    private String paramType;

    private Integer level;

    private String fieldKey;

    private String fieldName;

    private String innerFieldPath;

    private String innerFieldType;

    private String outerFieldPath;

    private String outerFieldType;

    private String fieldParent;

    private String fieldHandleType;

    private String fieldHandleValue;

    private String fieldCheck;

    private String fieldSplit;

    private String configValue;

    private String extInfo;

    private Date createdAt;

    private String createBy;

    private Date updatedAt;

    private String updateBy;

    private FieldHandleTypeVo fieldHandleTypeVo;

    private Map<String, ValidateItem> validateItemMap;

    private List<ParamsMapConfigVo> children = Lists.newArrayList();
}
