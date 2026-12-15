import { useEffect, useRef } from 'react';
import { createPortal } from 'react-dom';
import { money } from '../../utils/payments';
export default function PaymentReceipt({ payment, obligation, close, memberView = false }) {
  const panel = useRef(null);
  useEffect(() => {
    const previous = document.activeElement;
    panel.current?.querySelector('button')?.focus();
    const key = event => {
      if(event.key==='Escape'){event.preventDefault();close();}
      if(event.key==='Tab'){
        const buttons=panel.current.querySelectorAll('button'),first=buttons[0],last=buttons[buttons.length-1];
        if(event.shiftKey && document.activeElement===first){event.preventDefault();last.focus();}
        if(!event.shiftKey && document.activeElement===last){event.preventDefault();first.focus();}
      }
    };
    document.addEventListener('keydown',key);
    return ()=>{document.removeEventListener('keydown',key);previous?.focus();};
  },[close]);
  const full = payment.entryMode === 'Full' && obligation.status === 'Fully paid' && !payment.deleted;
  return createPortal(<div className="payment-receipt-modal" role="dialog" aria-modal="true" aria-labelledby="receipt-title" ref={panel}>
    <article className="plate payment-receipt">
      <span className="admin-eyebrow">{memberView ? "TITANFORGE · MEMBER RECEIPT" : "TITANFORGE · MANUAL RECEIPT"}</span><h2 id="receipt-title">{payment.deleted?'Trashed receipt':full?'Full settlement receipt':'Instalment receipt'}</h2>
      <p>Staff-recorded receipt of externally received funds. This is not an electronic gateway confirmation or a tax invoice.</p>
      <dl>{Object.entries({'Internal receipt reference':payment.reference,'Member':obligation.memberName,'Package':`${obligation.packageName} · ${obligation.durationMonths} months`,'Original agreed amount':money(obligation.agreedAmount),'This instalment':money(payment.amount),'Date received':payment.paymentDate,'Method':payment.paymentMethod,...(payment.recordedBy?{'Recorded by':payment.recordedBy}:{}),'Current total collected':money(obligation.receivedAmount),'Current remaining balance':money(obligation.remainingAmount),'Expected remaining date':obligation.expectedDate || 'Not scheduled','Financial status':payment.deleted?'Trashed · excluded from collected revenue':obligation.status}).map(([label,value])=><div key={label}><dt>{label}</dt><dd>{value}</dd></div>)}</dl>
      <p>Current balance reflects all non-trashed verified receipts at display time. Membership access is managed separately.</p>
      <div className="actions-row no-print"><button className="btn btn-primary" onClick={()=>window.print()}>Print receipt</button><button className="btn btn-ghost" onClick={close}>Close receipt</button></div>
    </article>
  </div>,document.body);
}
