appName = 'employees'
warPath = '/tmp/employees.war'

if appName in AdminApp.list().splitlines():
    print 'Updating application...'

    AdminApp.update(appName, 'app', [
        '-operation', 'update',
        '-contents', warPath
    ])
else:
    print 'Installing application...'

    AdminApp.install(warPath, [
        '-appname', appName,
        '-contextroot', '/employees'
    ])

AdminConfig.save()

appManager = AdminControl.queryNames(
    'type=ApplicationManager,process=server1,*'
)

if not AdminControl.queryNames('type=Application,name=employees,process=server1,*'):
    AdminControl.invoke(appManager, 'startApplication', appName)

print 'Deployment completed'
