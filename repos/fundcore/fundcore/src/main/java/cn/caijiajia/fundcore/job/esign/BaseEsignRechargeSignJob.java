package cn.caijiajia.fundcore.job.esign;


class BaseEsignRechargeSignJob extends ESignRechargeSignJob {
    /**
     * 设置动态数据源路由
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        return externalData;
    }
}
