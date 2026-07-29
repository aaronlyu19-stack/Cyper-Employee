package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.OssLogBO;
import cn.caijiajia.lendengine.common.bo.paging.PagingResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Auther: handian
 * @Date: 2021/1/13 2:50 下午
 * @Description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OssLogResp {
    private PagingResult<OssLogBO> pagingResult;
}
