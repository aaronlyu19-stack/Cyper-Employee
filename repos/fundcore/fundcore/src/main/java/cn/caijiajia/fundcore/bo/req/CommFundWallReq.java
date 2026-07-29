package cn.caijiajia.fundcore.bo.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通用接受fundwall请求
 *
 * @author huchen
 * @date 2024/10/27
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommFundWallReq {

    private String bank;

    /**
     * 通用入参内容
     */
    private String content;
}

