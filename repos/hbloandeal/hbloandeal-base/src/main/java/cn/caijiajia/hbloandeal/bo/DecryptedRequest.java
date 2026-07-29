package cn.caijiajia.hbloandeal.bo;

import lombok.*;

/**
 * @ClassName DecryptedRequest
 * @Author wangzhenbin
 * @Date 2019/7/9 2:15 PM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DecryptedRequest {

    private String plainRequest;

    private int skVersion;
}
