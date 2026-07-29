package cn.caijiajia.accountingoperation.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2019/12/19 10:01
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TagInfoEnumResp {
    private List<TagBase> assetList;

    private List<TagBase> obtainTagList;

    private List<TagBase> belongTagList;

    private List<TagBase> processTagList;

    private List<TagBase> outTableTagList;

    private List<TagBase> handleTagList;

    private List<TagBase> tagGroupList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TagBase{
        private String name;
        private String Code;
    }


}
