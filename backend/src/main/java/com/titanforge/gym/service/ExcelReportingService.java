package com.titanforge.gym.service;

import com.titanforge.gym.exception.BusinessRuleException;
import org.apache.poi.ss.usermodel.*;import org.apache.poi.ss.util.CellRangeAddress;import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.*;
import java.io.*;import java.math.*;import java.time.*;import java.util.*;import java.util.concurrent.Semaphore;

/** Validated database snapshots. User strings are written only as literal STRING cells. */
@Service
public class ExcelReportingService {
 private final BusinessReportingService reports;private final Clock clock;private final Semaphore slots=new Semaphore(2);
 public ExcelReportingService(BusinessReportingService r,Clock c){reports=r;clock=c;}
 /** Export only the server-reconciled analytics snapshot using the existing literal-cell/precision safeguards. */
 public byte[] analytics(AnalyticsService.Snapshot snapshot,AnalyticsService analytics)throws IOException{
  if(!slots.tryAcquire())throw new BusinessRuleException(429,"Reports are busy. Try again shortly.");
  try(var wb=new SXSSFWorkbook(100);var out=new ByteArrayOutputStream()){
   wb.setCompressTempFiles(true);wb.getXSSFWorkbook().getProperties().getCoreProperties().setCreator("TitanForge");var st=new Styles(wb);var summary=sheet(wb,"Summary",5);title(summary,"TitanForge analytics",st,5);
   text(summary,3,1,snapshot.data().scope(),st.note);text(summary,4,1,"Dates "+snapshot.data().from()+" to "+snapshot.data().to()+" | business date "+snapshot.data().businessDate()+" | zone "+snapshot.data().businessZone(),st.note);text(summary,5,1,"Generated "+snapshot.generatedAt()+" | displayed fingerprint "+snapshot.fingerprint(),st.note);
   text(summary,7,1,"Metric",st.header);text(summary,7,2,"Value",st.header);text(summary,7,3,"Basis",st.header);int row=8;var percentage=wb.createCellStyle();percentage.cloneStyleFrom(st.body);percentage.setDataFormat(wb.createDataFormat().getFormat("0.00\"%\""));
   for(var m:snapshot.data().metrics()){text(summary,row,1,m.label(),st.body);text(summary,row,3,m.basis(),st.note);if(m.value()==null)text(summary,row,2,"Not available",st.note);else if(m.type().equals("MONEY"))value(summary,row,2,m.value(),"MONEY",st);else if(m.type().equals("COUNT"))value(summary,row,2,Long.valueOf(m.value()),"COUNT",st);else if(m.type().equals("PERCENT")){var c=cell(summary,row,2);c.setCellValue(new BigDecimal(m.value()).doubleValue());c.setCellStyle(percentage);}else text(summary,row,2,m.value(),st.body);row++;}summary.setColumnWidth(1,43*256);summary.setColumnWidth(2,25*256);summary.setColumnWidth(3,85*256);summary.createFreezePane(2,8);
   Map<String,List<AnalyticsService.Row>> sections=new LinkedHashMap<>();for(var r:analytics.rows(snapshot))if(!r.section().equals("Summary"))sections.computeIfAbsent(r.section(),x->new ArrayList<>()).add(r);
   for(var section:sections.entrySet()){String name=org.apache.poi.ss.util.WorkbookUtil.createSafeSheetName(section.getKey());Sheet s=sheet(wb,name,6);title(s,"TitanForge "+section.getKey(),st,6);String[] headers={"Label","Metric","Value","Unit","Basis"};for(int i=0;i<headers.length;i++)text(s,7,i+1,headers[i],st.header);int r=8;for(var item:section.getValue()){text(s,r,1,item.label(),st.body);text(s,r,2,item.metric(),st.body);text(s,r,4,item.unit(),st.body);text(s,r,5,item.basis(),st.note);if(item.value()==null)text(s,r,3,"Not available",st.note);else if(item.unit().equals("MONEY"))value(s,r,3,item.value(),"MONEY",st);else if(item.unit().equals("COUNT"))value(s,r,3,Long.valueOf(item.value()),"COUNT",st);else text(s,r,3,item.value(),st.body);r++;}s.createFreezePane(2,8);s.setAutoFilter(new CellRangeAddress(7,Math.max(7,r-1),1,5));for(int i=1;i<=5;i++)s.setColumnWidth(i,(i==5?70:i==1?45:25)*256);}
   wb.setActiveSheet(0);wb.write(out);return out.toByteArray();
  }finally{slots.release();}
 }
 @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
 public byte[] export(String kind,LocalDate from,LocalDate to,String status,String query)throws IOException{
  if(!slots.tryAcquire())throw new BusinessRuleException(429,"Reports are busy. Try the download again shortly.");
  try{var detail=reports.data(kind,from,to,status,query);var collections=kind.equals("payments")?paymentCollections(detail):kind.equals("revenue")?detail:reports.data("revenue",from,to,"All","");var balances=kind.equals("balances")?detail:reports.data("balances",null,null,"All","");
   try(var wb=new SXSSFWorkbook(100);var out=new ByteArrayOutputStream()){
    wb.setCompressTempFiles(true);wb.getXSSFWorkbook().getProperties().getCoreProperties().setCreator("TitanForge");
    var styles=new Styles(wb);var summary=sheet(wb,"Summary",8);((org.apache.poi.xssf.streaming.SXSSFSheet)summary).setRandomAccessWindowSize(-1);title(summary,"TitanForge financial summary",styles,8);text(summary,4,1,"Generated "+LocalDateTime.now(clock).withNano(0)+" | PKR",styles.note);
    text(summary,5,1,"Received dates: "+Objects.toString(from,"Beginning")+" to "+Objects.toString(to,"Latest")+" (inclusive)",styles.note);
    text(summary,6,1,"Report: "+kind+" | Status: "+status+" | Search: "+(query.isBlank()?"All":query),styles.note);
    table(wb,styles,kind.equals("revenue")?"Collections":"Records",detail,from,to,status,query);
    if(!kind.equals("revenue"))table(wb,styles,"Collections",collections,from,to,kind.equals("payments")?status:"All",kind.equals("payments")?query:"");
    if(!kind.equals("balances"))table(wb,styles,"Balances",balances,null,null,"All","");
    Map<String,BigDecimal> months=new TreeMap<>(),packages=new TreeMap<>(),ledgers=new TreeMap<>();
    for(var row:collections.rows()){String ledger=row.get(0).toString(),pack=row.get(1).toString();BigDecimal value=decimal(row.get(5));String month=row.get(3)==null?"Undated (legacy)":YearMonth.from((LocalDate)row.get(3)).toString();months.merge(month+" | "+ledger,value,BigDecimal::add);packages.merge(ledger+" | "+pack,value,BigDecimal::add);ledgers.merge(ledger,value,BigDecimal::add);}
    BigDecimal outstanding=BigDecimal.ZERO,overdue=BigDecimal.ZERO;Map<String,long[]> states=new LinkedHashMap<>();Map<String,BigDecimal> stateBalances=new LinkedHashMap<>();for(String s:List.of("Fully paid","Partially paid","Unpaid")){states.put(s,new long[]{0});stateBalances.put(s,BigDecimal.ZERO);}for(var row:balances.rows()){BigDecimal value=decimal(row.get(5));outstanding=outstanding.add(value);if(row.get(6)!=null&&((LocalDate)row.get(6)).isBefore(LocalDate.now(clock))&&value.signum()>0)overdue=overdue.add(value);String s=row.get(7).toString();states.computeIfAbsent(s,k->new long[]{0})[0]++;stateBalances.merge(s,value,BigDecimal::add);}
    heading(summary,8,1,3,"Collected revenue",styles);heading(summary,8,5,7,"Current receivables",styles);
    text(summary,9,1,"Gym dues",styles.body);value(summary,9,3,ledgers.getOrDefault("Gym dues",BigDecimal.ZERO),"MONEY",styles);
    text(summary,10,1,"Platform subscriptions",styles.body);value(summary,10,3,ledgers.getOrDefault("Platform subscriptions",BigDecimal.ZERO),"MONEY",styles);
    text(summary,9,5,"Outstanding PKR",styles.body);value(summary,9,7,outstanding,"MONEY",styles);text(summary,10,5,"Overdue PKR",styles.body);value(summary,10,7,overdue,"MONEY",styles);
    text(summary,12,1,kind.equals("payments")?"Collections: Paid, non-trashed rows matching payment filters.":"Collections: Paid, non-trashed receipts in the received-date range. Other report filters do not apply.",styles.note);
    text(summary,13,1,kind.equals("balances")?"Balances: current obligations matching creation-date, status and search filters.":"Balances: all current gym obligations. Receipt and membership filters do not apply.",styles.note);
    heading(summary,15,1,3,"Monthly collected revenue",styles);heading(summary,15,5,7,"Package-wise collections",styles);
    text(summary,16,1,"Month / ledger",styles.header);text(summary,16,3,"Collected PKR",styles.header);text(summary,16,5,"Ledger / package",styles.header);text(summary,16,7,"Collected PKR",styles.header);
    int left=17;for(var e:months.entrySet()){text(summary,left,1,e.getKey(),styles.body);value(summary,left++,3,e.getValue(),"MONEY",styles);}if(months.isEmpty())text(summary,left++,1,"No collections in scope",styles.note);
    int right=17;for(var e:packages.entrySet()){text(summary,right,5,e.getKey(),styles.body);value(summary,right++,7,e.getValue(),"MONEY",styles);}if(packages.isEmpty())text(summary,right++,5,"No collections in scope",styles.note);
    int row=Math.max(left,right)+2;heading(summary,row++,1,3,"Obligation payment statuses",styles);text(summary,row,1,"Status",styles.header);text(summary,row,2,"Obligations",styles.header);text(summary,row++,3,"Outstanding PKR",styles.header);
    for(var e:states.entrySet()){text(summary,row,1,e.getKey(),styles.body);value(summary,row,2,e.getValue()[0],"COUNT",styles);value(summary,row++,3,stateBalances.getOrDefault(e.getKey(),BigDecimal.ZERO),"MONEY",styles);}
    row+=2;heading(summary,row++,1,3,"Receipt statuses",styles);text(summary,row,1,"Ledger / status",styles.header);text(summary,row,2,"Records",styles.header);text(summary,row++,3,"Recorded PKR",styles.header);
    if(kind.equals("payments")){Map<String,Long> counts=new TreeMap<>();Map<String,BigDecimal> amounts=new TreeMap<>();for(var r:detail.rows()){String label=r.get(8)+" / "+(Boolean.TRUE.equals(r.get(9))?"Trashed":"Retained");counts.merge(label,1L,Long::sum);amounts.merge(label,decimal(r.get(5)),BigDecimal::add);}for(var e:counts.entrySet()){text(summary,row,1,"Gym dues / "+e.getKey(),styles.body);value(summary,row,2,e.getValue(),"COUNT",styles);value(summary,row++,3,amounts.get(e.getKey()),"MONEY",styles);}}
    else for(var r:reports.paymentStatuses(from,to)){text(summary,row,1,r.get("ledger")+" / "+r.get("status")+" / "+(Boolean.TRUE.equals(r.get("trashed"))||"1".equals(r.get("trashed").toString())?"Trashed":"Retained"),styles.body);value(summary,row,2,r.get("records"),"COUNT",styles);value(summary,row++,3,r.get("amount"),"MONEY",styles);}
    text(summary,row+1,1,"Receipt statuses use received dates. Pending, failed and trashed amounts are not collected revenue.",styles.note);

    summary.setColumnWidth(1,53*256);summary.setColumnWidth(2,15*256);summary.setColumnWidth(3,23*256);summary.setColumnWidth(4,3*256);summary.setColumnWidth(5,58*256);summary.setColumnWidth(6,3*256);summary.setColumnWidth(7,23*256);
    summary.setAutobreaks(true);wb.setActiveSheet(0);wb.write(out);return out.toByteArray();
   }
  }finally{slots.release();}
 }
 private ReportQueries.Data paymentCollections(ReportQueries.Data payments){var rows=new ArrayList<List<Object>>();for(var r:payments.rows())if("Paid".equals(r.get(8))&&!Boolean.TRUE.equals(r.get(9)))rows.add(Arrays.asList("Gym dues",r.get(11),r.get(0),r.get(6),r.get(7)==null?"Unspecified":r.get(7),r.get(5)==null?"0.00":r.get(5)));return new ReportQueries.Data(List.of(new ReportQueries.Column("Ledger","TEXT"),new ReportQueries.Column("Package","TEXT"),new ReportQueries.Column("Payment ID","ID"),new ReportQueries.Column("Received date","DATE"),new ReportQueries.Column("Payment method","TEXT"),new ReportQueries.Column("Collected PKR","MONEY")),rows);}
 private void table(SXSSFWorkbook wb,Styles styles,String name,ReportQueries.Data data,LocalDate from,LocalDate to,String status,String search){Sheet s=sheet(wb,name,data.columns().size()+1);title(s,"TitanForge "+name,styles,data.columns().size()+1);text(s,4,1,"Generated "+LocalDateTime.now(clock).withNano(0)+" | PKR",styles.note);text(s,5,1,"Dates "+Objects.toString(from,"Beginning")+" to "+Objects.toString(to,"Latest")+" | Status "+status+" | Search "+(search.isBlank()?"All":search),styles.note);text(s,6,1,"Blank IDs, references and sources mean not recorded. Legacy receipts are not retrospectively assigned to packages.",styles.note);int row=7;for(int c=0;c<data.columns().size();c++)text(s,row,c+1,data.columns().get(c).title(),styles.header);row++;for(var record:data.rows()){for(int c=0;c<record.size();c++)value(s,row,c+1,record.get(c),data.columns().get(c).type(),styles);row++;}s.createFreezePane(2,8);s.setRepeatingRows(new CellRangeAddress(0,7,-1,-1));s.setAutoFilter(new CellRangeAddress(7,Math.max(7,row-1),1,data.columns().size()));for(int c=0;c<data.columns().size();c++)s.setColumnWidth(c+1,(data.columns().get(c).type().equals("TEXT")?36:24)*256);s.setColumnWidth(1,24*256);}
 private Sheet sheet(SXSSFWorkbook wb,String name,int columns){var s=wb.createSheet(name);s.setDisplayGridlines(false);s.setDefaultRowHeightInPoints(14);s.setColumnWidth(0,2*256);s.getPrintSetup().setLandscape(true);s.getPrintSetup().setFitWidth((short)1);s.getPrintSetup().setFitHeight((short)0);s.setFitToPage(true);for(short i=0;i<4;i++)s.setMargin(i,.25);((org.apache.poi.xssf.streaming.SXSSFSheet)s).setTabColor(new org.apache.poi.xssf.usermodel.XSSFColor(new byte[]{(byte)255,(byte)87,34}));return s;}
 private void title(Sheet s,String title,Styles st,int width){text(s,1,1,title,st.title);for(int i=2;i<width;i++){var c=cell(s,1,i);c.setCellStyle(st.title);}s.getRow(1).setHeightInPoints(23);text(s,2,1,s.getSheetName(),st.note);}
 private static Cell cell(Sheet s,int r,int c){Row row=s.getRow(r);if(row==null)row=s.createRow(r);Cell cell=row.getCell(c);return cell==null?row.createCell(c):cell;}
 private static void text(Sheet s,int r,int c,String text,CellStyle style){Cell cell=cell(s,r,c);cell.setCellValue(text==null?"":text);cell.setCellStyle(style);}
 private static BigDecimal decimal(Object v){return v==null?BigDecimal.ZERO:new BigDecimal(v.toString());}
 private static void value(Sheet s,int r,int c,Object v,String type,Styles st){Cell cell=cell(s,r,c);cell.setCellStyle(st.body);if(v==null)return;switch(type){case "MONEY"->{BigDecimal amount=decimal(v).setScale(2,RoundingMode.UNNECESSARY);double numeric=amount.doubleValue();if(BigDecimal.valueOf(numeric).setScale(2,RoundingMode.HALF_UP).compareTo(amount)!=0||amount.precision()>15)throw new BusinessRuleException(422,"An amount exceeds Excel numeric precision. Use the exact-decimal CSV export.");cell.setCellValue(numeric);cell.setCellStyle(st.money);}case "DATE"->{cell.setCellValue(((LocalDate)v).atStartOfDay());cell.setCellStyle(st.date);}case "COUNT"->{cell.setCellValue(((Number)v).doubleValue());cell.setCellStyle(st.count);}case "BOOLEAN"->cell.setCellValue(Boolean.TRUE.equals(v));default->{cell.setCellValue(v.toString());if(type.equals("STATUS"))cell.setCellStyle(st.status(v.toString()));}}}
 private void heading(Sheet s,int r,int start,int end,String title,Styles st){for(int c=start;c<=end;c++)text(s,r,c,c==start?title:"",st.section);}
 private static class Styles {
  final CellStyle body,title,header,note,money,date,count,section,paid,pending,inactive;
  Styles(Workbook w){body=w.createCellStyle();Font font=w.createFont();font.setFontName("Arial");font.setFontHeightInPoints((short)10);body.setFont(font);body.setVerticalAlignment(VerticalAlignment.CENTER);
   title=copy(w);Font t=w.createFont();t.setFontName("Arial");t.setFontHeightInPoints((short)14);t.setBold(true);title.setFont(t);title.setBorderBottom(BorderStyle.THIN);title.setBottomBorderColor(IndexedColors.ORANGE.getIndex());
   header=copy(w);header.setFillForegroundColor(IndexedColors.GREY_80_PERCENT.getIndex());header.setFillPattern(FillPatternType.SOLID_FOREGROUND);Font h=w.createFont();h.setFontName("Arial");h.setFontHeightInPoints((short)10);h.setBold(true);h.setColor(IndexedColors.WHITE.getIndex());header.setFont(h);header.setAlignment(HorizontalAlignment.CENTER);header.setWrapText(true);
   note=copy(w);Font n=w.createFont();n.setFontName("Arial");n.setFontHeightInPoints((short)10);n.setItalic(true);n.setColor(IndexedColors.GREY_50_PERCENT.getIndex());note.setFont(n);
   section=copy(w);section.setFillForegroundColor(IndexedColors.LIGHT_ORANGE.getIndex());section.setFillPattern(FillPatternType.SOLID_FOREGROUND);
   money=copy(w);money.setDataFormat(w.createDataFormat().getFormat("\"PKR\" #,##0.00;[Red](\"PKR\" #,##0.00)"));money.setAlignment(HorizontalAlignment.RIGHT);
   count=copy(w);count.setDataFormat(w.createDataFormat().getFormat("#,##0"));count.setAlignment(HorizontalAlignment.RIGHT);date=copy(w);date.setDataFormat(w.createDataFormat().getFormat("yyyy-mm-dd"));
   paid=color(w,IndexedColors.LIGHT_GREEN);pending=color(w,IndexedColors.LIGHT_YELLOW);inactive=color(w,IndexedColors.ROSE);
  }
  CellStyle copy(Workbook w){var c=w.createCellStyle();c.cloneStyleFrom(body);return c;}CellStyle color(Workbook w,IndexedColors color){var c=copy(w);c.setFillForegroundColor(color.getIndex());c.setFillPattern(FillPatternType.SOLID_FOREGROUND);return c;}
  CellStyle status(String status){return Set.of("Paid","Fully paid","Active").contains(status)?paid:Set.of("Pending","Partially paid","Unpaid","PendingPayment").contains(status)?pending:inactive;}
 }
}
