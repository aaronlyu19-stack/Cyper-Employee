(function () {
  return (params, callack) => {
    var reqParams = { openAcctChannel: params.channel || '', openAcctScene: params.scene || '' };
    asyncNetworkingClient('/creditpay/enjoyPay/app/home/unified/jumpUrl', 'get', reqParams, { showLoading: true }, (response) => {
      const isSuccess = response.success == true;
      const data = response.data;
      if (isSuccess) {
        openUrl(data.jumpUrl);
        exit();
      } else {
        toast(data.message);
        exit();
      }
    });
  };
})();
