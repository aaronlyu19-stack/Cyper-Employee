package cn.caijiajia.fundcore.bo.redistest;

import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class RedisTestBo {

    /**
     * rediskey
     */
    private String key;

    /**
     * redisvalue
     */
    private String value;

    /**
     * redis 类型
     */
    private String type;
}
