package cn.caijiajia.fundcore.util.substitutor;

/**
 * @author chenlong
 * @title: Var, 定义一些常量STR
 * @date 2019-04-23 14:31
 */
public class Var {
    public static final String CURR_DATE = "CURR_DATE";
    public static final String LOOKUP_VAL_PREFIX = "LOOKUP_VAL_PREFIX_";

    public static final String CURR_DATE_LOOKUP_VAL_PREFIX = "LOOKUP_VAL_PREFIX_CURR_DATE";
    public static final String PC_ID = "pcId";

    /**
     * confplus 的gw_file_resource需要增加 nas.resource.id.default
     */
    public static final String NAS_RESOURCE_ID_DEFAULT = "nas.resource.id.default";
    public static final String FILEGW_RESOURCE_ID_DEFAULT = "filegw.resource.id.default";
    public static final String REQUEST_ID = "requestId";
    public static final String INTERFACE_ID = "INTERFACE_ID";
    public static final String UUID = "UUID";
    public static final String FILE_PATH_ID = "FILE_PATH_ID";

    public static final String IDEMPONTENT_ACCEPT_MSG = "幂等受理";

    /**
     * queue name
      */
    public static final String FILEGW_QUEUE_DISTRIBUTE_JOB = "filegw.queue.distribute.job";
    public static final String FILEGW_EXCHANGE_DISTRIBUTE_JOB = "filegw.exchange.distribute.job";

    public static final String BIZ_DATE = "bizDate";

    public static final String SRC_EXT_FILE_SUFFIX = "srcExtFile";

    public static final String DEST_EXT_FILE_SUFFIX = "destExtFile";

    public static final String FILE_GW_PARSE_SRC_FILE = "/FILE_GW_PARSE_SRC_FILE";

}