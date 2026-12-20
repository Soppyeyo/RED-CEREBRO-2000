#!/usr/bin/env python3
import sys
from pathlib import Path
import xml.etree.ElementTree as ET
ns='{http://schemas.android.com/apk/res/android}'
forbidden=('READ_CONTACTS','WRITE_CONTACTS','BIND_ACCESSIBILITY_SERVICE','BIND_NOTIFICATION_LISTENER_SERVICE','SYSTEM_ALERT_WINDOW','REQUEST_INSTALL_PACKAGES','READ_SMS','RECEIVE_SMS','SEND_SMS','MANAGE_EXTERNAL_STORAGE','QUERY_ALL_PACKAGES','AgentService','NoticeReader')
root=ET.parse('app/src/main/AndroidManifest.xml').getroot()
app=root.find('application')
assert app.attrib.get(ns+'allowBackup')=='false'
assert app.attrib.get(ns+'usesCleartextTraffic')=='false'
assert not any(x.attrib.get(ns+'exported')=='true' and x.tag!='activity' for x in app)
assert not any(x.tag=='service' for x in app)
source=ET.tostring(root,encoding='unicode')
assert not any(x in source for x in forbidden)
for arg in sys.argv[1:]:
    contents=Path(arg).read_text()
    assert not any(x in contents for x in forbidden), 'Componente o permiso sensible detectado en '+arg
    assert 'application-debuggable' not in contents, 'APK depurable'
print('NEXUS_SECURITY_MANIFEST_OK')
