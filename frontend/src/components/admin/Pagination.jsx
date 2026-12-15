export default function Pagination({page,size,total,onPage,onSize,disabled=false}) {
  const pages=Math.ceil(total/size);
  return <nav className="admin-pagination" aria-label="Table pagination">
    <span aria-live="polite">{total===0?'0 records':`${page*size+1}–${Math.min((page+1)*size,total)} of ${total}`}</span>
    <label>Rows per page <select value={size} onChange={e=>onSize(Number(e.target.value))} disabled={disabled}>
      {[25,50,100].map(n=><option key={n}>{n}</option>)}
    </select></label>
    <button type="button" className="btn btn-ghost btn-sm" disabled={disabled||page===0} onClick={()=>onPage(page-1)}>Previous</button>
    <span>Page {pages? page+1:0} of {pages}</span>
    <button type="button" className="btn btn-ghost btn-sm" disabled={disabled||page+1>=pages} onClick={()=>onPage(page+1)}>Next</button>
  </nav>;
}
