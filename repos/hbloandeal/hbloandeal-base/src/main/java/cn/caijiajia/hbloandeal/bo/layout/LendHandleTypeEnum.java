package cn.caijiajia.hbloandeal.bo.layout;

/**
 * 借款试算组件化步骤操作类型
 *
 * @author 郭永康
 * @date 2022/04/11 下午2:22
 */
public enum LendHandleTypeEnum {

    QUERY_DATA("获取数据"),
    HANDLE_DATA("处理数据"),
    BUILD_DATA("组装数据");

    String describe;

    LendHandleTypeEnum(String describe) {
        this.describe = describe;
    }
}
