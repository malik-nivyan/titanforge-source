import {sessionEpoch} from '../auth/session.js';
export const captureReportContext=()=>({epoch:sessionEpoch('staff'),gym:globalThis.sessionStorage?.getItem('tf_gym_id')??null});
export const isReportContextCurrent=c=>c?.epoch===sessionEpoch('staff')&&c.gym===(globalThis.sessionStorage?.getItem('tf_gym_id')??null);
// Downloads use a fixed local filename and a server-authorized CSV response.
export function saveCsv(blob, kind, context) {
  saveReport(blob,kind,'csv',context);
}
export function reportFilename(kind,format='csv') {
  if(!['csv','xlsx'].includes(format)||!['payments','balances','memberships','revenue','analytics'].includes(kind))throw new Error('Unknown report format.');
  return `titanforge-${kind}.${format}`;
}
export function saveReport(blob, kind, format='csv', context) {
  if(context&&!isReportContextCurrent(context))return false;
  const filename=reportFilename(kind,format);
  const url=URL.createObjectURL(blob),link=document.createElement('a');
  link.href=url;link.download=filename;document.body.append(link);link.click();link.remove();
  setTimeout(()=>URL.revokeObjectURL(url),1000);
}
export async function reportError(error) {
  const data=error?.response?.data;
  if(data instanceof Blob){try{const body=JSON.parse(await data.text());if(typeof body.message==='string')return body.message;}catch{/* fall back to the existing HTTP error message */}}
  return null;
}
export function reportParams({from='',to='',status='All',query=''}) {
  if(from&&to&&from>to)throw new Error('The start date must not follow the end date.');
  return {...(from?{from}:{}),...(to?{to}:{}),status,query};
}
