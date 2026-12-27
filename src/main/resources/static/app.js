"use strict";

const $ = id => document.getElementById(id);
const esc = value => String(value ?? "—").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
const paths = {
  overview:"M3 3h8v8H3z M15 3h6v5h-6z M15 12h6v9h-6z M3 15h8v6H3z",
  students:"M16 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2 M10 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8 M20 21v-2a4 4 0 0 0-3-3.9 M16 3.2a4 4 0 0 1 0 7.6",
  rooms:"M3 20h18 M5 20V4h14v16 M9 20v-6h6v6 M8 8h2 M14 8h2",
  fees:"M5 3h14v18l-3-2-4 2-4-2-3 2z M8 8h8 M8 12h8",
  maintenance:"M14 6a5 5 0 0 0-6 6L3 17l4 4 5-5a5 5 0 0 0 6-6l-4 3-3-3z",
  leaves:"M4 6h16v15H4z M4 10h16 M8 3v5 M16 3v5 M8 14h3",
  history:"M3 12a9 9 0 1 0 3-6 M3 4v6h6 M12 7v5l3 2",
  profile:"M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8 M4 21a8 8 0 0 1 16 0",
  payments:"M3 6h18v13H3z M3 10h18 M7 15h4",
  beds:"M3 19V7 M21 19v-6a3 3 0 0 0-3-3H9v5 M3 15h18 M5 10h4v5",
  arrow:"M9 5l7 7-7 7",
  plus:"M12 5v14 M5 12h14"
};
const icon = name => '<span class="ico" aria-hidden="true"><svg viewBox="0 0 24 24"><path d="'+(paths[name] || paths.overview)+'"/></svg></span>';
const nav = {
  admin:[["overview","Overview"],["students","Students"],["rooms","Rooms"],["fees","Fees & payments"],["maintenance","Maintenance"],["leaves","Leave requests"],["history","Allocation history"],["profile","Admin profiles"]],
  student:[["overview","Overview"],["profile","My profile"],["rooms","My room"],["fees","My fees"],["payments","Payments"],["maintenance","Maintenance"],["leaves","Leave requests"],["history","Room history"]]
};
const state = {portal:"admin",page:"overview",studentId:null,offset:0,query:"",historyId:"",rows:[],request:0};
const pageSize = 15;
let toastTimer;
function toast(message, error=false){
  const el=$("toast"); el.textContent=message; el.className="toast"+(error?" error":""); el.hidden=false;
  clearTimeout(toastTimer); toastTimer=setTimeout(()=>el.hidden=true,3500);
}
async function api(path, method="GET", body){
  const options={method,headers:{Accept:"application/json"}};
  if(body!==undefined){options.headers["Content-Type"]="application/json"; options.body=JSON.stringify(body);}
  const response=await fetch(path,options);
  const text=await response.text();
  if(!response.ok) throw new Error(text && text.length<250 ? text : "Request failed ("+response.status+")");
  if(!text) return null;
  try{return JSON.parse(text);}catch{return text;}
}
function navigate(page){
  state.page=page; state.offset=0; state.query=""; state.rows=[];
  $("sidebar").classList.remove("open"); render();
}
function chrome(){
  $("crumb-portal").textContent=state.portal==="admin"?"Admin":"Student";
  $("crumb-page").textContent=nav[state.portal].find(n=>n[0]===state.page)?.[1] || "Overview";
  $("student-picker").hidden=state.portal!=="student";
  document.querySelectorAll("[data-portal]").forEach(b=>b.classList.toggle("selected",b.dataset.portal===state.portal));
  $("navigation").innerHTML=nav[state.portal].map(([key,label])=>'<button data-page="'+key+'" class="'+(key===state.page?"active":"")+'">'+icon(key)+esc(label)+'</button>').join("");
}
const art = '<svg viewBox="0 0 420 200" preserveAspectRatio="xMidYMax meet" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">'+
  '<circle cx="327" cy="37" r="22" fill="#f4d789"/><path d="M0 174 Q75 137 145 165 T300 154 T420 155 V200 H0Z" fill="#b6d9c4"/>'+
  '<path d="M36 178h350" stroke="#72aa95" stroke-width="2"/><path d="M83 171V88l79-29 98 23v89Z" fill="#78b39c" stroke="#438c79" stroke-width="2"/>'+
  '<path d="M162 59v112H83V88Z" fill="#acd5b9" stroke="#438c79" stroke-width="2"/><path d="M77 88l85-34 103 25-5 7-98-23-79 32Z" fill="#397e6c"/>'+
  '<path d="M250 171V99l59-22 67 16v78Z" fill="#93c4a6" stroke="#438c79" stroke-width="2"/><path d="M309 77v94h-59V99Z" fill="#b8d9b7" stroke="#438c79" stroke-width="2"/>'+
  '<g fill="#3f8676"><path d="M96 99l13-5v15l-13 5z M118 91l13-5v15l-13 5z M140 83l13-5v15l-13 5z M96 123l13-5v15l-13 5z M118 115l13-5v15l-13 5z M140 107l13-5v15l-13 5z M175 79l14 3v14l-14-3z M201 85l14 3v14l-14-3z M227 91l14 3v14l-14-3z M175 104l14 3v14l-14-3z M201 110l14 3v14l-14-3z M227 116l14 3v14l-14-3z M262 106l13-5v15l-13 5z M284 98l13-5v15l-13 5z M319 95l13 3v14l-13-3z M345 101l13 3v14l-13-3z M319 120l13 3v14l-13-3z M345 126l13 3v14l-13-3z"/></g>'+
  '<path d="M182 171v-29l20 4v25" fill="#397e6c"/><g fill="#4e967b"><circle cx="56" cy="142" r="15"/><circle cx="45" cy="153" r="11"/><circle cx="65" cy="154" r="12"/><circle cx="392" cy="142" r="15"/></g><path d="M56 151v26 M392 151v26" stroke="#397e6c" stroke-width="3"/></svg>';
function heading(title,subtitle,button=""){
  return '<div class="page-head"><div><div class="eyebrow">'+(state.portal==="admin"?"Administration":"Student workspace")+'</div><h1>'+esc(title)+'</h1><p class="sub">'+esc(subtitle)+'</p></div>'+button+'</div>';
}
function button(label,action,kind="primary"){return '<button class="'+kind+'" data-action="'+action+'">'+esc(label)+'</button>';}
function stat(label,value,foot,ico){
  return '<div class="stat"><div class="stat-top"><span>'+esc(label)+'</span><span class="stat-icon">'+icon(ico)+'</span></div><div class="stat-value">'+esc(value)+'</div><div class="stat-foot">'+esc(foot)+'</div></div>';
}
function hero(title,subtitle){
  return '<section class="hero"><div class="hero-copy"><div class="eyebrow">Hostel operations</div><h1>'+esc(title)+'</h1><p class="sub">'+esc(subtitle)+'</p></div><div class="hero-art">'+art+'</div></section>';
}
async function adminOverview(){
  const d=await api("/api/admin/dashboard"), o=d.occupancy, percent=Number(o.occupancyPercent||0);
  return hero("Hostel overview","A live snapshot of room occupancy, fees and daily requests.")+
    '<div class="stats">'+stat("Total rooms",o.rooms,"Rooms in the hostel","rooms")+stat("Available beds",o.availableBeds,"Of "+o.totalBeds+" total beds","beds")+
    stat("Outstanding fees",d.outstandingFees,"Unpaid fee records","fees")+stat("Pending leaves",d.pendingLeaves,"Awaiting a decision","leaves")+'</div>'+
    '<div class="dashboard-grid"><section class="panel"><div class="panel-head"><div><div class="eyebrow">Capacity</div><h2>Room occupancy</h2></div><span class="badge good">'+percent.toFixed(1)+'%</span></div>'+
    '<p class="sub">'+esc(o.assignedStudents)+' students are currently assigned a bed.</p><div class="meter"><span style="width:'+Math.min(100,Math.max(0,percent))+'%"></span></div>'+
    '<div class="meter-label"><span>'+esc(o.assignedStudents)+' occupied</span><span>'+esc(o.availableBeds)+' available</span></div></section>'+
    '<section class="panel"><div class="panel-head"><div><div class="eyebrow">Shortcuts</div><h2>Quick actions</h2></div></div><div class="quick-list">'+
    [["students","Manage students"],["rooms","Manage rooms"],["maintenance","Review maintenance ("+d.openMaintenanceRequests+" open)"],["leaves","Review leave requests"]].map(([p,l])=>'<button class="quick" data-page="'+p+'">'+icon(p)+esc(l)+'<span class="arrow">'+icon("arrow")+'</span></button>').join("")+
    '</div></section></div>';
}
async function studentOverview(){
  if(!state.studentId) return heading("Student workspace","Enter a student ID in the workspace selector to view that student’s records.")+'<div class="notice">Choose a student ID to continue.</div>';
  const p=await api(studentBase()+"/profile");
  return hero("Welcome, "+p.name,"View your hostel profile, room, fees and requests.")+
    '<div class="stats">'+stat("Student ID",p.id,"Profile reference","profile")+stat("Assigned room",p.roomId ?? "None","Room reference","rooms")+'</div>'+
    '<section class="panel"><div class="panel-head"><h2>Student services</h2></div><div class="quick-list">'+
    [["fees","View fees"],["maintenance","Maintenance requests"],["leaves","Leave requests"],["history","Room history"]].map(([k,l])=>'<button class="quick" data-page="'+k+'">'+icon(k)+esc(l)+'<span class="arrow">'+icon("arrow")+'</span></button>').join("")+'</div></section>';
}
function studentBase(){return "/api/student/"+state.studentId;}
function badge(v){
  const good=["RESOLVED","APPROVED","ASSIGNED"].includes(v), wait=["OPEN","PENDING","IN_PROGRESS"].includes(v);
  return '<span class="badge '+(good?"good":wait?"wait":"")+'">'+esc(v)+'</span>';
}
const money = v => Number(v ?? 0).toLocaleString(undefined,{minimumFractionDigits:2,maximumFractionDigits:2});
const col = (label,key,format=esc) => [label,row=>format(row[key])];
const tableDefs = {
  students:{title:"Students",desc:"Manage student records and room assignments.",path:"/api/admin/students",columns:[col("ID","id"),col("Name","name"),col("Email","email"),col("Room ID","roomId")],create:"student",actions:["editStudent","assign","vacate","deleteStudent"]},
  rooms:{title:"Rooms",desc:"Review room capacity and occupancy.",path:"/api/admin/rooms",columns:[col("ID","id"),col("Room","roomNumber"),col("Capacity","capacity"),col("Occupied","currentOccupancy")],create:"room",actions:["capacity","deleteRoom"]},
  fees:{title:"Fees & payments",desc:"Outstanding monthly fee records.",path:"/api/admin/fees/outstanding",columns:[col("ID","id"),col("Student","studentId"),col("Month","billingMonth"),col("Amount","amount",money),col("Paid","paidAmount",money)],create:"fee",actions:["pay","feeHistory"]},
  maintenance:{title:"Maintenance",desc:"Review and update hostel maintenance requests.",path:"/api/admin/maintenance",columns:[col("ID","id"),col("Student","studentId"),col("Description","description"),col("Status","status",badge),col("Staff","assignedStaff")],actions:["updateMaintenance"]},
  leaves:{title:"Leave requests",desc:"Review student leave applications.",path:"/api/admin/leaves",columns:[col("ID","id"),col("Student","studentId"),col("From","startDate"),col("To","endDate"),col("Reason","reason"),col("Status","status",badge)],actions:["decide"]},
  profile:{title:"Admin profiles",desc:"Create or update administration profile records.",path:null,create:"adminProfile",actions:[]},
  history:{title:"Allocation history",desc:"Look up a student’s room changes.",path:null,columns:[col("ID","id"),col("Action","action",badge),col("From room","fromRoomId"),col("To room","toRoomId"),col("Time","occurredAt")],actions:[]}
};
const studentDefs = {
  fees:{title:"My fees",desc:"Monthly fee records and payments made.",suffix:"/fees",columns:[col("Month","billingMonth"),col("Amount","amount",money),col("Paid","paidAmount",money)]},
  payments:{title:"Payments",desc:"Your recorded payment history.",suffix:"/payments",columns:[col("Payment ID","id"),col("Fee ID","feeId"),col("Amount","amount",money),col("Date","paidAt")]},
  maintenance:{title:"Maintenance",desc:"Submit and track maintenance requests.",suffix:"/maintenance",create:"studentMaintenance",columns:[col("ID","id"),col("Description","description"),col("Status","status",badge),col("Staff","assignedStaff")]},
  leaves:{title:"Leave requests",desc:"Submit a leave request and view its decision.",suffix:"/leaves",create:"studentLeave",columns:[col("ID","id"),col("From","startDate"),col("To","endDate"),col("Reason","reason"),col("Status","status",badge)]},
  history:{title:"Room history",desc:"Your assignment, transfer and vacancy events.",suffix:"/room-history",columns:[col("Action","action",badge),col("From room","fromRoomId"),col("To room","toRoomId"),col("Time","occurredAt")]}
};
const actionLabels={editStudent:"Edit",assign:"Assign",vacate:"Vacate",deleteStudent:"Delete",capacity:"Capacity",deleteRoom:"Delete",pay:"Payment",feeHistory:"Payments",updateMaintenance:"Update",decide:"Decide"};
function table(columns,rows,actions=[]){
  if(!rows.length)return '<div class="empty">No records found.</div>';
  return '<div class="table-wrap"><table><thead><tr>'+columns.map(([label])=>'<th>'+esc(label)+'</th>').join("")+
    (actions.length?'<th>Actions</th>':"")+'</tr></thead><tbody>'+rows.map((r,i)=>'<tr>'+columns.map(([,fn])=>'<td>'+fn(r)+'</td>').join("")+
    (actions.length?'<td><div class="actions">'+actions.map(a=>'<button class="small-btn" data-row-action="'+a+'" data-index="'+i+'">'+actionLabels[a]+'</button>').join("")+'</div></td>':"")+'</tr>').join("")+'</tbody></table></div>';
}
function pager(page){
  if(!page || !Number.isInteger(page.totalPages))return "";
  return '<div class="pager"><span>Page '+(state.offset+1)+' of '+Math.max(1,page.totalPages)+'</span><div class="actions">'+
    '<button class="small-btn" data-page-step="-1" '+(state.offset===0?"disabled":"")+'>Previous</button>'+
    '<button class="small-btn" data-page-step="1" '+(state.offset+1>=page.totalPages?"disabled":"")+'>Next</button></div></div>';
}
async function listPage(){
  const student=state.portal==="student";
  if(student && !state.studentId)return heading("Student workspace","Select a student ID to continue.");
  if(student && ["profile","rooms"].includes(state.page)){
    const data=await api(studentBase()+(state.page==="profile"?"/profile":"/room"));
    const fields=state.page==="profile"?[["ID",data.id],["Name",data.name],["Email",data.email],["Room ID",data.roomId]]:
      [["Room ID",data.id],["Room number",data.roomNumber],["Capacity",data.capacity],["Occupied",data.currentOccupancy]];
    return heading(state.page==="profile"?"My profile":"My room","Student record details.")+
      '<section class="panel">'+table([["Field",r=>esc(r[0])],["Value",r=>esc(r[1])]],fields)+'</section>';
  }
  const def=student?studentDefs[state.page]:tableDefs[state.page];
  if(!def)return "";
  let head=heading(def.title,def.desc,def.create?button("＋ Add "+({student:"student",room:"room",fee:"fee",adminProfile:"profile",studentMaintenance:"request",studentLeave:"leave"}[def.create] || "record"),"create"):"");
  if(!student && state.page==="profile"){
    return head+'<section class="panel"><form id="profile-lookup" class="toolbar"><input name="id" type="number" min="1" required placeholder="Admin profile ID"><button class="secondary">Find profile</button></form><div id="profile-result"></div></section>';
  }
  if(!student && state.page==="history" && !state.historyId){
    return head+'<section class="panel"><form id="history-lookup" class="toolbar"><input name="id" type="number" min="1" required placeholder="Student ID"><button class="secondary">View history</button></form></section>';
  }
  let path=student?studentBase()+def.suffix:def.path;
  if(!student && state.page==="history")path="/api/admin/allocations/history/student/"+state.historyId;
  if(!student && state.page==="students" && state.query)path+="?query="+encodeURIComponent(state.query);
  const paged=student || ["students","fees","maintenance","leaves","history"].includes(state.page);
  if(paged)path+=(path.includes("?")?"&":"?")+"page="+state.offset+"&size="+pageSize;
  const result=await api(path), rows=Array.isArray(result)?result:(result.content || []);
  state.rows=rows;
  let toolbar="";
  if(!student && state.page==="students")toolbar='<form id="search-form" class="toolbar"><input name="query" placeholder="Search name or email" value="'+esc(state.query)+'"><button class="secondary">Search</button></form>';
  if(!student && state.page==="history")toolbar='<form id="history-lookup" class="toolbar"><input name="id" type="number" min="1" required value="'+esc(state.historyId)+'"><button class="secondary">View history</button></form>';
  return head+'<section class="panel">'+toolbar+table(def.columns,rows,def.actions || [])+pager(Array.isArray(result)?null:result)+'</section>';
}
async function render(){
  chrome(); const ticket=++state.request;
  $("content").innerHTML='<div class="notice">Loading workspace…</div>';
  try{
    let html=state.page==="overview"?await (state.portal==="admin"?adminOverview():studentOverview()):await listPage();
    if(ticket===state.request)$("content").innerHTML=html;
  }catch(e){
    if(ticket===state.request)$("content").innerHTML=heading("Unable to load","Check that the Spring Boot application is running and the record exists.")+
      '<div class="notice">'+esc(e.message)+'</div>'+button("Try again","refresh","secondary");
  }
}

const field=(name,label,type="text",value="",extra={})=>({name,label,type,value,...extra});
const studentFields=r=>[field("name","Full name","text",r?.name || ""),field("email","Email","email",r?.email || "")];
const forms={
  student:()=>({title:"Add student",fields:studentFields(),path:"/api/admin/students",method:"POST"}),
  editStudent:r=>({title:"Edit student",fields:studentFields(r),path:"/api/admin/students/"+r.id,method:"PUT"}),
  room:()=>({title:"Create room",fields:[field("roomNumber","Room number","number"),field("capacity","Bed capacity","number")],path:"/api/admin/rooms",method:"POST"}),
  capacity:r=>({title:"Update room capacity",fields:[field("capacity","Bed capacity","number",r.capacity)],path:"/api/admin/rooms/"+r.id+"/capacity",method:"PATCH",
    query:true}),
  assign:r=>({title:"Assign or transfer room",fields:[field("roomId","Room ID","number")],
    submit:v=>api("/api/admin/students/"+r.id+"/assign/"+v.roomId,"PUT")}),
  vacate:r=>({title:"Vacate room",fields:[],submit:()=>api("/api/admin/students/"+r.id+"/room","DELETE")}),
  deleteStudent:r=>({title:"Delete student",fields:[],message:"Delete "+r.name+"? This removes the student record.",submit:()=>api("/api/admin/students/"+r.id,"DELETE")}),
  deleteRoom:r=>({title:"Delete room",fields:[],message:"Delete room "+r.roomNumber+"? Only empty rooms can be deleted.",submit:()=>api("/api/admin/rooms/"+r.id,"DELETE")}),
  fee:()=>({title:"Create monthly fee",fields:[field("studentId","Student ID","number"),field("billingMonth","Billing month · first day","date"),field("amount","Amount","decimal")],
    path:"/api/admin/fees",method:"POST"}),
  pay:r=>({title:"Record payment",fields:[field("amount","Payment amount","decimal",moneyRaw(r.amount-r.paidAmount))],path:"/api/admin/fees/"+r.id+"/payments",method:"POST"}),
  updateMaintenance:r=>({title:"Update maintenance request",fields:[field("status","Status","select",r.status,{options:["OPEN","IN_PROGRESS","RESOLVED"]}),
    field("assignedStaff","Assigned staff","text",r.assignedStaff || "",{optional:true})],path:"/api/admin/maintenance/"+r.id,method:"PATCH"}),
  decide:r=>({title:"Decide leave request",fields:[field("status","Decision","select","APPROVED",{options:["APPROVED","REJECTED"]})],
    path:"/api/admin/leaves/"+r.id+"/decision",method:"PATCH"}),
  adminProfile:()=>({title:"Create admin profile",fields:profileFields(),path:"/api/admin/profiles",method:"POST"}),
  editProfile:r=>({title:"Update admin profile",fields:profileFields(r),path:"/api/admin/profiles/"+r.id,method:"PUT"}),
  studentMaintenance:()=>({title:"Submit maintenance request",fields:[field("description","Description","textarea")],
    path:studentBase()+"/maintenance",method:"POST"}),
  studentLeave:()=>({title:"Submit leave request",fields:[field("startDate","Start date","date"),field("endDate","End date","date"),field("reason","Reason","textarea")],
    path:studentBase()+"/leaves",method:"POST"})
};
function moneyRaw(v){return Math.max(0,Number(v)).toFixed(2);}
function profileFields(r){return [field("fullName","Full name","text",r?.fullName || ""),field("email","Email","email",r?.email || ""),
  field("department","Department","text",r?.department || "")];}
function fieldHtml(f){
  let input;
  const attrs='name="'+esc(f.name)+'" '+(f.optional?"":"required");
  if(f.type==="select")input='<select '+attrs+'>'+f.options.map(o=>'<option '+(o===f.value?"selected":"")+' value="'+esc(o)+'">'+esc(o)+'</option>').join("")+'</select>';
  else if(f.type==="textarea")input='<textarea '+attrs+' maxlength="1000">'+esc(f.value || "")+'</textarea>';
  else{
    const type=f.type==="decimal"?"number":f.type;
    const range=f.type==="number"?' min="1" step="1"':f.type==="decimal"?' min="0.01" step="0.01"':"";
    input='<input '+attrs+' type="'+type+'" value="'+esc(f.value ?? "")+'"'+range+'>';
  }
  return '<label class="field">'+esc(f.label)+input+'</label>';
}
let activeForm=null;
function openForm(kind,row){
  if(!forms[kind])return;
  activeForm=forms[kind](row);
  $("modal-title").textContent=activeForm.title;
  $("modal-form").innerHTML=(activeForm.message?'<p class="sub">'+esc(activeForm.message)+'</p>':"")+
    activeForm.fields.map(fieldHtml).join("")+'<p class="modal-error" id="form-error" hidden></p>'+
    '<div class="actions"><button class="primary" type="submit">'+(kind.startsWith("delete") || kind==="vacate"?"Confirm":"Save")+'</button>'+
    '<button class="secondary" type="button" data-close>Cancel</button></div>';
  $("modal").showModal();
}
function closeForm(){if($("modal").open)$("modal").close();activeForm=null;}
$("modal-form").addEventListener("submit",async e=>{
  e.preventDefault(); if(!activeForm)return;
  const f=activeForm, values=Object.fromEntries(new FormData(e.currentTarget).entries());
  f.fields.forEach(x=>{if(x.type==="number" || x.type==="decimal")values[x.name]=Number(values[x.name]);});
  const submit=e.currentTarget.querySelector('[type="submit"]');submit.disabled=true;
  try{
    if(f.submit)await f.submit(values);
    else if(f.query)await api(f.path+"?capacity="+values.capacity,f.method);
    else await api(f.path,f.method,values);
    closeForm();toast("Changes saved");render();
  }catch(err){$("form-error").textContent=err.message;$("form-error").hidden=false;submit.disabled=false;}
});
async function showPayments(id){
  try{
    const p=await api("/api/admin/fees/"+id+"/payments?size=100");
    $("modal-title").textContent="Payment history · Fee "+id;
    $("modal-form").innerHTML=table([col("ID","id"),col("Amount","amount",money),col("Date","paidAt")],p.content || [])+
      '<button class="secondary" type="button" data-close>Close</button>';
    activeForm=null;$("modal").showModal();
  }catch(e){toast(e.message,true);}
}
document.addEventListener("click",e=>{
  const portal=e.target.closest("[data-portal]");
  if(portal){
    state.portal=portal.dataset.portal;state.historyId="";navigate("overview");return;
  }
  const page=e.target.closest("[data-page]");
  if(page){navigate(page.dataset.page);return;}
  const step=e.target.closest("[data-page-step]");
  if(step){state.offset=Math.max(0,state.offset+Number(step.dataset.pageStep));render();return;}
  const close=e.target.closest("[data-close],#close-modal");
  if(close){closeForm();return;}
  const action=e.target.closest("[data-action]");
  if(action){
    if(action.dataset.action==="refresh")render();
    if(action.dataset.action==="create"){
      const def=(state.portal==="student"?studentDefs:tableDefs)[state.page];if(def)openForm(def.create);
    }
    return;
  }
  const rowAction=e.target.closest("[data-row-action]");
  if(rowAction){
    const r=state.rows[Number(rowAction.dataset.index)], kind=rowAction.dataset.rowAction;
    if(!r)return;
    if(kind==="feeHistory")showPayments(r.id);
    else openForm(kind,r);
  }
  const edit=e.target.closest("[data-edit-profile]");
  if(edit && state.profileResult)openForm("editProfile",state.profileResult);
  const vacate=e.target.closest("[data-vacate]");
  if(vacate)openForm("vacate",{id:Number(vacate.dataset.vacate)});
});
$("student-form").addEventListener("submit",async e=>{
  e.preventDefault();const id=Number($("student-id").value);
  if(!Number.isInteger(id)||id<1)return;
  try{await api("/api/student/"+id+"/profile");state.studentId=id;navigate("overview");}
  catch(err){state.studentId=null;toast(err.message,true);render();}
});
document.addEventListener("submit",async e=>{
  const form=e.target;
  if(!["search-form","history-lookup","profile-lookup"].includes(form.id))return;
  e.preventDefault();const values=new FormData(form);
  if(form.id==="search-form"){state.query=String(values.get("query") || "").trim();state.offset=0;render();}
  if(form.id==="history-lookup"){state.historyId=String(values.get("id"));state.offset=0;render();}
  if(form.id==="profile-lookup"){
    try{
      const p=await api("/api/admin/profiles/"+values.get("id"));state.profileResult=p;
      $("profile-result").innerHTML=table([["Field",r=>esc(r[0])],["Value",r=>esc(r[1])]],
        [["ID",p.id],["Name",p.fullName],["Email",p.email],["Department",p.department]])+
        '<div class="actions"><button class="secondary" data-edit-profile>Edit profile</button></div>';
    }catch(err){toast(err.message,true);}
  }
});
$("menu-toggle").addEventListener("click",()=>$("sidebar").classList.toggle("open"));
$("modal").addEventListener("close",()=>{activeForm=null;});
render();
