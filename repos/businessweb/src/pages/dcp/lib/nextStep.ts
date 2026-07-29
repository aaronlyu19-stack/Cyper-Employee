import { jump } from '@/utils/index';

export const nextStep = (
  type: string,
  params: any,
  url: string,
  options = {},
) => {
  const local = 'huanbei://mPaaS/';
  let _router = '';
  switch (type) {
    case 'IDENTIFICATION':
      _router = `${local}enjoyPayOpenAccountIDVerify`;
      break;
    case 'FACE':
      _router = `${local}enjoyPayOpenAccountFace`;
      break;
    case 'DEBIT_CARD':
      _router = `${local}enjoyPayOpenAccountDebitCard`;
      break;
    case 'HOME_PAGE':
      _router = 'huanbei://enjoyPayHomeNew?__popToRoot=1';
      break;
    case 'ACCOUNT_OPEN_GUIDE':
      _router = `${local}enjoyPayPrePageNew`;
      break;
    case 'MODIFY_USER_INFO_RESULT':
      _router = `${local}enjoyPayUpdateAccountInfoResult`;
      break;
    case 'MODIFY_USER_INFO':
      _router = `${local}enjoyPayUpdateAccountInfo`;
      break;
    case 'BIND_CARD':
      // _router = local + '/dcp-face'
      // jump(local + '/dcp-identification');
      break;
    case 'BIND_FAIL_CARD':
      _router = `${local}enjoyPayBindPayFailReason`;
      break;
    case 'ACCOUNT_OPEN':
      _router = `${local}enjoyPayOpenAccountResult`;
      break;
    case 'AUDITING_OPEN_PAGE':
      _router = url;
      break;
    case 'SAFE_PAGE':
      _router = `${local}enjoyPayFallbackPage`;
      break;
    default:
      _router = '';
      break;
  }
  jump(_router, params, options);
};
