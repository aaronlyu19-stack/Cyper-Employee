package cn.caijiajia.hbloandeal.common.resp.h5;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用以接收h5 bizflow执行数据
 *
 * @author hh～～
 * @date 2022/2/22 下午2:35
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5LendContext {

    private Object req;

    private Object resp;

}
