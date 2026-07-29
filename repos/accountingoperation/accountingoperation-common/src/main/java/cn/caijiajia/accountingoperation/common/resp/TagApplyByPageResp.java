package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.resp.tag.TagApplyResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2019/12/17 16:39
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TagApplyByPageResp {
    /**
     * 返回记录
     */
    private List<TagApplyRecordResp> tagApplyRecordRespList;
    /**
     * 总共条数
     */
    private Integer totalSize;
    /**
     * 失败条数
     */
    private Integer totalErrorSize;

    /**
     * 标签组
     */
    private String typeGroup;

    /**
     * 标签类容：BUYBACK-回购标
     */
    private String tagType;

    /**
     * 回购标签类型
     */
    private String tagTypeDetail;

    /**
     * 重复打标判断标示 0-需要确认，1-不需要确认
     */
    private int confirmFlag;
    /**
     * 上传成功订单条数
     */
    private Integer succOrderSize;
    /**
     * 上传成功分期条数
     */
    private Integer succPlanSize;
    /**
     * 上传失败订单条数
     */
    private Integer failOrderSize;
    /**
     * 上传失败分期条数
     */
    private Integer failPlanSize;

    /**
     * 是否展示归属资方金额0-展示，1-不展示
     */
    private int showBank;

    private List<TagApplyResult> applyResults;

}
