window.onerror = (message, source, lineno, colno, error) => {
  const logger = window?.head?.getLogger(
    `${window?.head?.CONTEXT_PATH}logging`,
  );
  const obj = {
    key: 'repayment-util-recordLog-onerror',
    message,
    source,
    lineno,
    colno,
    error,
  };
  logger?.log(
    Object.keys(obj)
      .map((val) => `${val}=${obj[val]}`)
      .join('&'),
  );
};

window.addEventListener(
  'unhandledrejection',
  (event) => {
    const logger = window?.head?.getLogger(
      `${window?.head?.CONTEXT_PATH}logging`,
    );
    const obj = {
      key: 'repayment-util-recordLog-unhandledrejection',
      err: event.reason || '',
    };
    logger?.log(
      Object.keys(obj)
        .map((val) => `${val}=${obj[val]}`)
        .join('&'),
    );
  },
  true,
);
