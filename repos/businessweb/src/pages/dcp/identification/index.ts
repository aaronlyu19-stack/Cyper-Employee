import { dynamic } from 'umi';

export default dynamic({
  loader: async function () {
    return await import(/*webpackChunkName: "identification"*/ './identification-page');
  },
});
