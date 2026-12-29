"""Reproduce the derived TSVs from sites.tsv, the baseline StarCatalog.java and de440s.bsp."""
from datetime import datetime, timedelta, date, UTC
from pathlib import Path
from zoneinfo import ZoneInfo, reset_tzpath
import csv, re, sys, tzdata
import numpy as np
from scipy.interpolate import CubicSpline
from skyfield.api import load
import erfa

reset_tzpath([])
assert tzdata.IANA_VERSION == '2026a'
data = Path(sys.argv[1])
e = load(sys.argv[2])
ts = load.timescale()
bodies = dict(Sun=10, Moon=301, Mercury=1, Venus=2, Mars=4, Jupiter=5, Saturn=6, Uranus=7, Neptune=8)
sites = {s: (float(y), float(x), ZoneInfo(z)) for s,y,x,z in list(csv.reader(
    (data/'sites.tsv').open(), delimiter='\t'))[1:]}

def table(name, header):
    out = (data/(name+'.tsv')).open('w')
    def add(*row):
        print(*row, sep='\t', file=out, flush=True)
    add(*header.split())
    return add

def iso(seconds):
    return datetime.fromtimestamp(seconds, UTC).isoformat().replace('+00:00','Z')

def observe(body, site, x):
    lat, lon, _ = sites[site]
    t = ts.utc(1970,1,1+x//86400,0,0,x%86400)
    a = e[399].at(t).observe(e[bodies[body]]).apparent()
    ra, dec, r = a.radec(epoch='date')
    gast = erfa.gst06a(2440587.5, x/86400, t.whole, t.tt_fraction)
    ha = gast + np.radians(lon) - ra.radians
    az, alt = erfa.hd2ae(ha, dec.radians, np.radians(lat))
    return ra.hours*15, dec.degrees, np.degrees(alt), np.degrees(az), r, ha, a

def signals(body, site, x):
    _, _, alt, _, r, ha, _ = observe(body,site,x)
    if body == 'Sun':
        return dict(H=alt+50/60, C=alt+6, N=alt+12, A=alt+18)
    if body == 'Moon':
        return dict(H=alt+34/60-np.degrees(np.arcsin(6378.137/r.km)-np.arcsin(1737.4/r.km)))
    return dict(H=alt+0.583, T=np.sin(ha))

day = table('days','id body site date periods')
def daily(body, site, d, tag=''):
    zone = sites[site][2]
    base = int(datetime.fromisoformat(d).replace(tzinfo=UTC).timestamp())
    times = np.arange(base-86400, base+172801, 300)
    inside = [datetime.fromtimestamp(int(x),zone).date().isoformat()==d for x in times]
    edges = times[1:][np.diff(inside)]
    periods = []
    if len(edges):
        fields = signals(body, site, times)
    for start, end in edges.reshape((-1,2)):
        events, states = [], []
        for field,y in fields.items():
            spline = CubicSpline(times,y)
            roots = spline.roots(extrapolate=False)
            selected = roots[(roots>=start)&(roots<end)]
            crossings = set()
            for root in selected:
                direction = '+' if spline(root,1)>0 else '-'
                if field=='T' and direction=='-':
                    continue
                crossings.add(direction)
                code = field if field=='T' else field+direction
                events.append((root, code))
            if field=='T':
                continue
            initial = '+' if spline(start-0.001)>0 else '-'
            status = ('NORMAL' if len(crossings)==2 else 'NO_SET' if '+' in crossings
                      else 'NO_RISE' if '-' in crossings else 'ALWAYS_ABOVE_HORIZON'
                      if initial=='+' else 'ALWAYS_BELOW_HORIZON')
            states.append(field+initial+status)
        if events:
            x = np.array([t for t,_ in events])
            before, after = signals(body,site,x-0.05), signals(body,site,x+0.05)
            for i,(t,code) in enumerate(events):
                k = code[0]
                sign = -1 if '-' in code else 1
                assert before[k][i]*sign < 0 < after[k][i]*sign, (body, site, d, t)
        stamps = [code+'@'+datetime.fromtimestamp(round(t),zone).isoformat() for t,code in sorted(events)]
        periods.append(iso(start)+'/'+iso(end)+'|'+','.join(states)+'|'+(','.join(stamps) or '-'))
    day(tag+body+'-'+site+'-'+d,body,site,d,';'.join(periods) or 'SKIPPED_DATE')

cases = {}
def add(group, site, dates, span=0, tag=''):
    for d in dates.split():
        for i in range(-span,span+1):
            for body in group:
                key = body,site,(date.fromisoformat(d)+timedelta(days=i)).isoformat()
                cases[key] = tag
basic = ['Sun','Moon','Mars']
for site,dates in {
    'prague':'2026-03-29 2026-10-25 2024-03-31 2024-10-27',
    'howe':'2026-04-05 2026-10-04', 'santiago':'2026-09-06',
    'sydney':'2026-04-05 2026-10-04', 'chatham':'2026-04-05 2026-09-27',
    'ny':'2023-03-12 2023-11-05', 'london':'2024-10-27',
    'apia':'2011-12-30', 'casey':'2010-03-04 2010-03-05'}.items():
    add(basic, site, dates,1)
for site in ['kolkata','phoenix','kiritimati']:
    add(basic,site,'2026-03-29')
for site,dates in {
    'tromso':'2026-05-16 2026-05-18 2026-07-27',
    'longyearbyen':'2020-06-21 2024-06-21 2024-12-21 2026-12-21',
    'mcmurdo':'2026-06-21 2026-12-21','stockholm':'2024-06-21',
    'seattle':'2024-06-21 2024-06-22','ny':'2024-03-20',
    'singapore':'2024-03-20', 'hassan':'2017-11-07'}.items():
    add(['Sun'],site,dates,1 if site=='tromso' else 0)
add(['Moon'],'tromso2','2024-06-17 2024-06-29 2024-08-31',1)
add(['Moon'],'longyearbyen','2024-01-03 2024-01-06 2024-01-16 2024-01-19',1)
epochs = [('singapore','2000-03-20'), ('sydney','2010-06-21'), ('ny','2020-09-22'),
          ('southcircle','2030-12-21'), ('northcircle','2040-03-20'), ('kiritimati','2050-06-21')]
for site,d in epochs:
    add(bodies, site,d)
for site, dates in [('prague','2024-03-31 2024-10-27'),('howe','2026-04-05 2026-10-04'),
                    ('casey','2010-03-04 2010-03-05')]:
    add(bodies,site,dates,1)
for site, dates in [('kathmandu','2026-03-29'),('longyearbyen','2026-12-21'),
                    ('north','2026-06-21'),('south','2026-12-21')]:
    add(bodies,site,dates)
for site,d in [('quito','2037-09-11'),('mcmurdo','2048-01-19'),('east','2003-11-04')]:
    add(bodies,site,d,tag='hold-')
add(["Moon"],"casey-test","2010-03-04 2010-03-05")
add(["Mars"],"casey-zero","2010-03-04 2010-03-05")
for key,tag in sorted(cases.items()):
    daily(*key,tag)

def sex(s):
    a,b,c = s.lstrip('+-').split(':')
    return (-1 if s[0]=='-' else 1)*(int(a)+int(b)/60+int(c)/3600)

stars = table('stars','id designation constellation name ra_h dec_deg brightness_mag type spectrum')
catalog = {}
for i,row in enumerate(re.findall(r'new Star\((.*)\)',Path(sys.argv[3]).read_text()),1):
    key, constellation, name, ra, dec, mag, kind, spec = re.findall(r'"([^"]*)"',row)
    identity = f'star-{i:03}'
    stars(identity,key,constellation,name,f'{sex(ra):.10f}',f'{sex(dec):.10f}',int(mag)/100,kind,spec)
    catalog[name] = identity, sex(ra)*15, sex(dec)
assert i==109

position = table('positions','id body site utc ra_deg dec_deg alt_deg az_deg distance unit phase_deg illumination_pct')
def fmt(x):
    return '-' if x is None else f'{x:.10f}'
def point(body,site,d,tag='',time='12:00:00'):
    instant = d+'T'+time+'Z'
    x = datetime.fromisoformat(instant).timestamp()
    lat,lon,_ = sites[site]
    phase,illum = None,None
    if body in bodies:
        ra,dec,alt,az,r,_,a = observe(body,site,x)
        dist,unit = r.au,'AU'
        if body=='Moon':
            dist,unit = r.km,'km'
            phase = a.phase_angle(e[10]).degrees
            illum = a.fraction_illuminated(e[10])*100
    else:
        body,ra,dec = catalog[body]
        t = ts.from_datetime(datetime.fromisoformat(instant))
        h = erfa.gmst06(2440587.5,x/86400,t.whole,t.tt_fraction)+np.radians(lon-ra)
        az,alt = np.degrees(erfa.hd2ae(h,np.radians(dec),np.radians(lat)))
        dist,unit = None,'-'
    position(tag+'pos-'+body+'-'+site+'-'+d,body,site,instant,fmt(ra),fmt(dec),fmt(alt),
             fmt(None if abs(lat)==90 else az),fmt(dist),unit,fmt(phase),fmt(illum))
for site,d in epochs+[('prague','2024-03-31'),('north','2026-06-21'),('south','2026-12-21')]:
    for body in list(bodies)+['Sirius','Mintaka','Polaris']:
        point(body,site,d)
for site,d in [('quito','2037-09-11'),('mcmurdo','2048-01-19'),('east','2003-11-04')]:
    for body in list(bodies)+['Canopus']:
        point(body,site,d,'hold-','03:17:36')
for d in range(19,23):
    point('Sun','prague',f'2024-03-{d}')
for d in ['2026-03-29','2024-04-02','2024-04-08','2024-04-15','2024-04-23','2024-04-24',
          '2024-04-07','2024-04-20','2024-04-09']:
    point('Moon','prague',d)
for body,dates in {'Mercury':'2024-04-11 2024-06-14','Venus':'2024-06-04 2025-03-23',
                   'Mars':'2023-11-18 2025-01-16','Jupiter':'2024-05-18 2024-12-07',
                   'Saturn':'2024-02-28 2024-09-08','Uranus':'2024-05-13 2024-11-17',
                   'Neptune':'2024-03-17 2024-09-21'}.items():
    for d in dates.split():
        point(body,'phoenix',d)

control = table('controls','id quantity inputs value unit uncertainty limit')
for instant in ['2000-01-01T12:00:00Z','1969-12-31T23:59:59.125Z','2000-02-29T00:00:00Z',
                '2024-02-29T23:59:59.750Z','2100-03-01T00:00:00Z','2025-01-01T00:00:00Z']:
    dt = datetime.fromisoformat(instant)
    m,mjd = erfa.cal2jd(dt.year,dt.month,dt.day)
    control('jd-'+instant[:10],'JD',instant,f'{m+mjd+(dt.timestamp()%86400)/86400:.10f}','day',3e-10,1e-9)
for site in ['prague','ny','east','west']:
    for h in [0,1]:
        instant = f'2026-10-25T0{h}:00:00Z'
        t = datetime.fromisoformat(instant)
        days = t.timestamp()/86400 - 10957.5
        lmst = (18.697375+24.065709824279*days+sites[site][1]/15)%24
        control('lmst-'+site+'-'+str(h),'LMST',site+','+instant,fmt(lmst),'h',0.1/3600,2/3600)
for i in range(19,23):
    instant = f'2024-03-{i}T12:00:00Z'
    t = ts.from_datetime(datetime.fromisoformat(instant))
    D = t.tt - 2451545
    g = np.radians(357.529+0.98560028*D)
    q = 280.459+0.98564736*D
    L = np.radians(q+1.915*np.sin(g)+0.02*np.sin(2*g))
    eps = np.radians(23.439-0.00000036*D)
    ra = np.degrees(np.arctan2(np.cos(eps)*np.sin(L),np.cos(L)))
    control('eot-'+str(i),'EOT',instant,fmt(((q-ra+180)%360-180)*4),'min',0.07,0.12)
    dpsi,deps = erfa.nut06a(t.whole,t.tt_fraction)
    for name,val in [('dpsi',dpsi),('deps',deps),('obliquity',erfa.obl06(t.whole,t.tt_fraction))]:
        control(name+'-'+str(i),name,instant,fmt(np.degrees(val)),'deg',1e-9,0.0005)
for i,(ha,dec,lat) in enumerate([(0,50,50),(180,-50,50),(90,0,50),(-90,0,50),
                                 (140,12,90),(-120,-30,-90),(360,20,0),(0.001,40,20),
                                 (-0.001,40,20),(90.001,0,0),(89.999,0,0)]):
    az,alt = np.degrees(erfa.hd2ae(*np.radians([ha,dec,lat])))
    arg = f'{ha},{dec},{lat}'
    control('alt-'+str(i),'ALT',arg,fmt(alt),'deg',1e-9,1e-6)
    if abs(lat)==90 or abs(alt)>89.999999:
        control('az-'+str(i),'AZ_ABSENT',arg,'-','-',0,0)
    else:
        control('az-'+str(i),'AZ',arg,fmt(az),'deg',1e-9,1e-6)
for i,s in enumerate(['-16:43','-00:18','+05:30','-16:43:30','00:00:00']):
    control('sex-'+str(i),'SEX',s,fmt(sex(s+':00' if s.count(':')==1 else s)),'deg',1e-9,1e-7)
