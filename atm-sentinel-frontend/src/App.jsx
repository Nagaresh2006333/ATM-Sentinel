import React,{useEffect,useState}from'react';import{Routes,Route,Navigate,NavLink,useNavigate}from'react-router-dom';import{ShieldCheck,LayoutDashboard,Monitor,ArrowLeftRight,ShieldAlert,Wrench,Wallet,ChartNoAxesCombined,ClipboardList,Users,LogOut,Bell,UserCircle,RefreshCw,Activity,ArrowDownToLine,ArrowUpFromLine,Search,Menu,X}from'lucide-react';import{AreaChart,Area,XAxis,YAxis,Tooltip,ResponsiveContainer,PieChart,Pie,Cell,BarChart,Bar}from'recharts';import{auth,admin,customer}from'./api';
const nav=[['/','Dashboard',LayoutDashboard],['/atms','ATMs',Monitor],['/transactions','Transactions',ArrowLeftRight],['/fraud','Fraud Alerts',ShieldAlert],['/maintenance','Maintenance',Wrench],['/cash','Cash Management',Wallet],['/reports','Reports',ChartNoAxesCombined],['/audit','Audit Logs',ClipboardList],['/customers','Customers',Users]];const unwrap=x=>Array.isArray(x)?x:Array.isArray(x?.content)?x.content:Array.isArray(x?.data)?x.data:[];const money=x=>Number(x||0).toLocaleString('en-IN',{style:'currency',currency:'INR',maximumFractionDigits:2});const nice=x=>String(x??'—').replaceAll('_',' ');const dt=x=>x?new Date(x).toLocaleString('en-IN'):'—';
function Login(){const[role,R]=useState('ADMIN'),[username,U]=useState('admin'),[password,P]=useState(''),[card,C]=useState(''),[pin,N]=useState(''),[err,E]=useState(''),[busy,B]=useState(false);const go=useNavigate();async function submit(e){e.preventDefault();B(true);E('');try{const r=role==='ADMIN'?await auth.admin({username,password}):await auth.customer({cardNumber:card.replace(/\s/g,''),pin});const token=r.data?.token||r.data?.accessToken||r.data?.access_token;if(!token)throw Error('No token found in login response');localStorage.setItem('atm_token',token);localStorage.setItem('atm_role',role);go(role==='ADMIN'?'/':'/customer')}catch(x){E(x.message)}finally{B(false)}}return <div className="login"><div className="loginbox"><div className="brand"><ShieldCheck/> <b>ATM <span>Sentinel</span></b></div><h1>Welcome back</h1><p>Sign in to your portal</p><div className="switch"><button className={role==='ADMIN'?'sel':''} onClick={()=>R('ADMIN')}>Admin</button><button className={role==='CUSTOMER'?'sel':''} onClick={()=>R('CUSTOMER')}>Customer</button></div><form onSubmit={submit}>{role==='ADMIN'?<><label>Username<input value={username} onChange={e=>U(e.target.value)} required/></label><label>Password<input type="password" value={password} onChange={e=>P(e.target.value)} required/></label></>:<><label>Card number<input value={card} onChange={e=>C(e.target.value.replace(/\D/g,'').slice(0,16))} maxLength="16" inputMode="numeric" required placeholder="Enter 16-digit card number"/></label><label>PIN<input type="password" value={pin} onChange={e=>N(e.target.value.replace(/\D/g,'').slice(0,4))} maxLength="4" inputMode="numeric" required placeholder="4-digit PIN"/></label></>}{err&&<div className="error">{err}</div>}<button className="primary wide" disabled={busy}>{busy?'Signing in…':'Sign in securely'}</button></form><small>Local simulation · No real banking connection</small></div></div>}
function Shell({title,children}){const[mobile,M]=useState(false),go=useNavigate();function logout(){localStorage.clear();go('/login')}return <div className="shell"><aside className={mobile?'sidebar open':'sidebar'}><div className="brand"><ShieldCheck/><b>ATM <span>Sentinel</span></b></div><nav>{nav.map(([p,t,I])=><NavLink key={p} to={p} end={p==='/'} onClick={()=>M(false)}><I size={18}/>{t}</NavLink>)}</nav><button className="logout" onClick={logout}><LogOut size={17}/>Logout</button></aside>{mobile&&<button className="scrim" onClick={()=>M(false)}/>}<main><header><button className="menubtn" onClick={()=>M(!mobile)}>{mobile?<X/>:<Menu/>}</button><div><h1>{title}</h1><p>ATM monitoring and management</p></div><div className="right"><Bell/><span className="admin"><UserCircle/> Admin</span></div></header><section className="content">{children}</section></main></div>}
function Protected({children,role='ADMIN'}){const t=localStorage.getItem('atm_token'),r=localStorage.getItem('atm_role');return !t?<Navigate to="/login"/>:r!==role?<Navigate to={r==='CUSTOMER'?'/customer':'/'}/>:children}
function Panel({title,children,action}){return <section className="panel"><div className="panelhead"><h3>{title}</h3>{action}</div>{children}</section>}
function Stat({title,value,icon:Icon,tone='purple'}){return <div className={'stat '+tone}><Icon/><div><small>{title}</small><b>{value??'—'}</b></div></div>}
function Table({rows,cols}){
  if(!rows.length)return <div className="empty">No records found</div>;
  return <div className="tablewrap"><table><thead><tr>{cols.map(c=><th key={c.k}>{c.t}</th>)}</tr></thead>
    <tbody>{rows.map((r,i)=><tr key={r.transaction_id||r.alert_id||r.atm_id||r.customer_id||r.failure_id||r.audit_id||i}>
      {cols.map(c=>{const value=r[c.k];const status=c.k==='status';return <td key={c.k}>{status&&value?<span className={'status status-'+String(value).toLowerCase()}>{nice(value)}</span>:c.f?c.f(value,r):(value??'—')}</td>})}
    </tr>)}</tbody></table></div>;
}
function useLoad(fn){
  const [data,D]=useState(null),[err,E]=useState(''),[busy,B]=useState(true),[tick,T]=useState(0);
  useEffect(()=>{
    let live=true;
    B(true); E('');
    fn().then(r=>{if(live)D(r.data)})
      .catch(e=>{if(live){D(null);E(e.message||'Unable to load data')}})
      .finally(()=>{if(live)B(false)});
    return()=>{live=false};
  },[tick]);
  return {data,err,busy,retry:()=>T(x=>x+1)};
}
function Dashboard(){
  const d=useLoad(admin.dashboard),t=useLoad(admin.transactions),r=useLoad(admin.reports);
  if(d.busy)return <div className="loading"><span className="spinner"/>Loading dashboard…</div>;
  if(d.err)return <div className="error">{d.err}<button className="secondary" onClick={d.retry}>Retry</button></div>;const s=r.data?.summary||{},daily=(r.data?.dailyActivity||[]).map(x=>({day:String(x.transactionDate).slice(5),count:+x.totalTransactions})),types=(r.data?.transactionTypeBreakdown||[]).map(x=>({name:nice(x.transaction_type),value:+x.totalTransactions}));return <><div className="stats"><Stat title="Total ATMs" value={d.data?.atms} icon={Monitor} tone="blue"/><Stat title="ATM cash in network" value={money(d.data?.atmCash)} icon={Wallet} tone="cyan"/><Stat title="Transactions today" value={d.data?.transactionsToday} icon={Activity}/><Stat title="Open fraud alerts" value={d.data?.openFraudAlerts} icon={ShieldAlert} tone="amber"/></div><div className="twocol"><Panel title="Transaction trend · last 7 days">{daily.length?<ResponsiveContainer width="100%" height={220}><AreaChart data={daily}><XAxis dataKey="day" stroke="#8794b3"/><YAxis stroke="#8794b3" allowDecimals={false}/><Tooltip/><Area dataKey="count" stroke="#c084fc" fill="#8b5cf6" fillOpacity={.2}/></AreaChart></ResponsiveContainer>:<div className="empty">No daily activity data yet</div>}</Panel><Panel title="Transaction types">{types.length?<div className="pie"><ResponsiveContainer width="55%" height={210}><PieChart><Pie data={types} dataKey="value" innerRadius={52} outerRadius={78}>{types.map((x,i)=><Cell key={x.name} fill={['#a855f7','#22d3ee','#64748b','#c084fc'][i%4]}/>)}</Pie><Tooltip/></PieChart></ResponsiveContainer><div>{types.map((x,i)=><p key={x.name}><i style={{background:['#a855f7','#22d3ee','#64748b','#c084fc'][i%4]}}/>{x.name}<b>{x.value}</b></p>)}</div></div>:<div className="empty">No breakdown data yet</div>}</Panel></div><Panel title="Recent transactions" action={<button className="iconbtn" onClick={t.retry} title="Refresh transactions"><RefreshCw size={15}/></button>}>
  {t.busy?<div className="loading"><span className="spinner"/>Loading transactions…</div>:
   t.err?<div className="error">{t.err}<button className="secondary" onClick={t.retry}>Retry</button></div>:
   <Table rows={unwrap(t.data).slice(0,5)} cols={[{k:'transaction_id',t:'Transaction ID'},{k:'transaction_type',t:'Type',f:nice},{k:'amount',t:'Amount',f:money},{k:'status',t:'Status'},{k:'transaction_time',t:'Date & time',f:dt}]}/>}
</Panel></>}
const pageConfig={transactions:{title:'Transactions',fn:admin.transactions,cols:[['transaction_id','Transaction ID'],['transaction_type','Type'],['atm_id','ATM ID'],['amount','Amount'],['status','Status'],['transaction_time','Date & time']]},fraud:{title:'Fraud Alerts',fn:admin.fraud,cols:[['alert_id','Alert ID'],['transaction_id','Transaction ID'],['reason','Reason'],['severity','Severity'],['status','Status'],['created_at','Created']]},maintenance:{title:'Failure Events',fn:admin.failures,cols:[['failure_id','Failure ID'],['atm_id','ATM ID'],['component_name','Component'],['event_type','Event'],['status','Status'],['occurred_at','Occurred']]},audit:{title:'Audit Logs',fn:admin.audit,cols:[['audit_id','Audit ID'],['actor_type','Actor'],['action','Action'],['entity_type','Entity'],['created_at','Date & time']]},customers:{title:'Customers',fn:admin.customers,cols:[['customer_id','Customer ID'],['full_name','Customer'],['email','Email'],['phone','Phone'],['status','Status']]},atms:{title:'ATM Network',fn:admin.atms,cols:[['atm_id','ATM ID'],['atm_code','ATM Code'],['location','Location'],['city','City'],['status','Status']]}};
function DataPage({kind}){
  const c=pageConfig[kind],q=useLoad(c.fn),[search,S]=useState('');
  const rows=unwrap(q.data).filter(x=>JSON.stringify(x).toLowerCase().includes(search.toLowerCase()));
  const cols=c.cols.map(([k,t])=>({k,t,f:k==='amount'?money:k.includes('time')||k==='created_at'||k==='occurred_at'?dt:k==='transaction_type'?nice:undefined}));
  return <>
    <div className="pagehead">
      <div><h2>{c.title}</h2><p>Review and monitor {c.title.toLowerCase()} across the ATM network.</p></div>
      <div className="pageactions"><input className="search" placeholder="Search records…" value={search} onChange={e=>S(e.target.value)}/>
        <button className="secondary" onClick={q.retry} disabled={q.busy}><RefreshCw size={15}/> Refresh</button></div>
    </div>
    <Panel title={`${c.title} · ${q.busy?'Loading':rows.length+' records'}`}>
      {q.busy?<div className="loading"><span className="spinner"/>Loading {c.title.toLowerCase()}…</div>:
       q.err?<div className="error">{q.err}<button className="secondary" onClick={q.retry}>Try again</button></div>:
       <Table rows={rows} cols={cols}/>}
    </Panel>
  </>;
}
function Cash(){const a=useLoad(admin.atms),[atm,A]=useState('1'),[amount,V]=useState('10000'),[key,K]=useState('refill-'+Date.now()),[msg,G]=useState('');async function submit(e){e.preventDefault();G('Submitting…');try{const r=await admin.refill({atmId:+atm,amount:+amount,idempotencyKey:key});G('Refill successful: '+JSON.stringify(r.data));K('refill-'+Date.now())}catch(x){G('Error: '+x.message)}}return <><div className="pagehead"><div><h2>Cash Management</h2><p>Record a simulated cash refill from the central vault.</p></div></div><div className="narrow"><Panel title="ATM cash refill"><form onSubmit={submit} className="form"><label>ATM<select value={atm} onChange={e=>A(e.target.value)}>{unwrap(a.data).map(x=><option value={x.atm_id} key={x.atm_id}>{x.atm_code} · {x.city}</option>)}</select></label><label>Amount (₹)<input type="number" min="1" value={amount} onChange={e=>V(e.target.value)}/></label><label>Idempotency key<input value={key} onChange={e=>K(e.target.value)}/></label><button className="primary">Submit refill</button>{msg&&<p className="muted">{msg}</p>}</form></Panel></div></>}
function Reports(){const q=useLoad(admin.reports);if(q.busy)return <div className="empty">Loading reports…</div>;if(q.err)return <div className="error">{q.err}</div>;const s=q.data?.summary||{};return <><div className="stats"><Stat title="Total transactions" value={s.totalTransactions} icon={Activity}/><Stat title="Withdrawals" value={money(s.totalWithdrawals)} icon={ArrowUpFromLine} tone="purple"/><Stat title="Deposits" value={money(s.totalDeposits)} icon={ArrowDownToLine} tone="cyan"/><Stat title="Transfers" value={money(s.totalTransfers)} icon={ArrowLeftRight} tone="blue"/></div><Panel title="Transaction type breakdown"><Table rows={q.data?.transactionTypeBreakdown||[]} cols={[{k:'transaction_type',t:'Type'},{k:'totalTransactions',t:'Count'},{k:'totalAmount',t:'Amount',f:money}]}/></Panel><Panel title="ATM activity"><Table rows={q.data?.atmActivity||[]} cols={[{k:'atm_code',t:'ATM'},{k:'city',t:'City'},{k:'totalTransactions',t:'Transactions'},{k:'successfulTransactions',t:'Successful'},{k:'failedTransactions',t:'Failed'},{k:'totalAmount',t:'Amount',f:money}]}/></Panel></>}
function Customer(){
  const q=useLoad(customer.accounts);
  const [mode,M]=useState('');
  const [atm,A]=useState('1');
  const [amount,V]=useState('500');
  const [msg,G]=useState('');
  const [history,H]=useState([]);
  const [historyBusy,HB]=useState(false);
  const [historyError,HE]=useState('');
  const go=useNavigate();

  async function submit(e){
    e.preventDefault();
    const body={amount:+amount,idempotencyKey:'customer-'+Date.now(),atmId:+atm};
    try{
      const r=mode==='withdraw'?await customer.withdraw(body):await customer.deposit(body);
      G(JSON.stringify(r.data));
      q.retry();
    }catch(x){G('Error: '+x.message)}
  }

  async function showHistory(){
    M('history');
    G('');
    HB(true);
    HE('');
    try{
      const r=await customer.history();
      H(unwrap(r.data));
    }catch(x){HE(x.message);setHistory([])}
    finally{HB(false)}
  }

  const accounts=unwrap(q.data);
  return <div className="customer">
    <header>
      <div className="brand"><ShieldCheck/><b>ATM <span>Sentinel</span></b></div>
      <button className="secondary" onClick={()=>{localStorage.clear();go('/login')}}><LogOut size={15}/> Exit</button>
    </header>
    <h1>Customer ATM Services</h1>
    <p className="muted">Select a service. This is a software simulation; no physical card insertion is required.</p>
    {q.busy?<div className="empty">Loading account…</div>:q.err?<div className="error">{q.err}<button onClick={q.retry}> Retry</button></div>:<>
      <div className="accounts">
        {accounts.map((x,i)=><div className="account" key={x.account_id||i}>
          <small>Account {x.account_number}</small>
          <b>••••••••</b>
          <small>Balance protected · Select Balance enquiry to view</small>
        </div>)}
      </div>
      <div className="services">
        {[
          ['Balance enquiry','balance'],
          ['Cash withdrawal','withdraw'],
          ['Cash deposit','deposit'],
          ['Transaction history / Mini statement','history']
        ].map(([label,key])=><button className={mode===key?'chosen':''}
          onClick={()=>key==='history'?showHistory():(M(key),G(''))} key={key}>{label}</button>)}
      </div>

      {mode==='balance'&&<Panel title="Balance enquiry">
        {accounts.length?accounts.map((x,i)=><p key={x.account_id||i}>
          Account {x.account_number}: <b>{money(x.balance)}</b>
        </p>):<div className="empty">No account information available</div>}
      </Panel>}

      {['withdraw','deposit'].includes(mode)&&<Panel title={mode==='withdraw'?'Cash withdrawal':'Cash deposit'}>
        <form className="form" onSubmit={submit}>
          <label>ATM ID<input value={atm} onChange={e=>A(e.target.value)} required/></label>
          <label>Amount (₹)<input type="number" min="100" step="100" value={amount} onChange={e=>V(e.target.value)} required/></label>
          <button className="primary">Continue</button>
          {msg&&<p className={msg.startsWith('Error:')?'error':'successmsg'}>{msg}</p>}
        </form>
      </Panel>}

       {mode==='history'&&<Panel title="Recent transactions · Mini statement" action={<button className="iconbtn" onClick={showHistory} title="Refresh mini statement"><RefreshCw size={15}/></button>}>
        {historyBusy?<div className="empty">Loading transaction history…</div>:
          historyError?<div className="error">{historyError}<button onClick={showHistory}> Retry</button></div>:
          <Table rows={history.slice(0,10)} cols={[
            {k:'transaction_id',t:'Transaction ID'},
            {k:'transaction_type',t:'Type',f:nice},
            {k:'amount',t:'Amount',f:money},
            {k:'status',t:'Status'},
            {k:'transaction_time',t:'Date & time',f:dt}
          ]}/>}
      </Panel>}
    </>}
  </div>
}
export default function App(){return <Routes><Route path="/login" element={<Login/>}/><Route path="/customer" element={<Protected role="CUSTOMER"><Customer/></Protected>}/><Route path="/" element={<Protected><Shell title="Admin Dashboard"><Dashboard/></Shell></Protected>}/><Route path="/atms" element={<Protected><Shell title="ATM Management"><DataPage kind="atms"/></Shell></Protected>}/><Route path="/transactions" element={<Protected><Shell title="Transactions"><DataPage kind="transactions"/></Shell></Protected>}/><Route path="/fraud" element={<Protected><Shell title="Fraud Alerts"><DataPage kind="fraud"/></Shell></Protected>}/><Route path="/maintenance" element={<Protected><Shell title="ATM Health & Maintenance"><DataPage kind="maintenance"/></Shell></Protected>}/><Route path="/cash" element={<Protected><Shell title="Cash Management"><Cash/></Shell></Protected>}/><Route path="/reports" element={<Protected><Shell title="Reports"><Reports/></Shell></Protected>}/><Route path="/audit" element={<Protected><Shell title="Audit Logs"><DataPage kind="audit"/></Shell></Protected>}/><Route path="/customers" element={<Protected><Shell title="Customers"><DataPage kind="customers"/></Shell></Protected>}/><Route path="*" element={<Navigate to="/login"/>}/></Routes>}
