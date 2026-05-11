#!/bin/bash

JAVA_OPTS=$JAVA_OPTS\ -Dlegacy.if.enabled=false\ -Dlogging.config=./log4j2.xml\ -Dlog4j.configuration=file:log4j2.xml\ -DENV=$ENV\ -DLOCATION=$LOCATION\ -DGRS_OVERRIDE=false\ -Dspring.profiles.active=$SPRING_PROFILES_ACTIVE\ -Dloader.main=com.ihg.offer.sync.AppRunner
JAVA_OPTS=$JAVA_OPTS\ -Xms$Xms\ -Xmx$Xmx\ -Djava.net.preferIPv4Stack=true
JAVA_OPTS=$JAVA_OPTS\ -Xlog:gc*,safepoint:file=/var/log/containers/gc.log:time,uptime:filecount=5,filesize=5M

# GC tuning options
JAVA_OPTS=$JAVA_OPTS\ -XX:+UseG1GC
JAVA_OPTS=$JAVA_OPTS\ -XX:InitiatingHeapOccupancyPercent=45
JAVA_OPTS=$JAVA_OPTS\ -XX:MaxGCPauseMillis=600
JAVA_OPTS=$JAVA_OPTS\ -XX:+UnlockExperimentalVMOptions
JAVA_OPTS=$JAVA_OPTS\ -XX:G1NewSizePercent=25
JAVA_OPTS=$JAVA_OPTS\ -XX:+UnlockExperimentalVMOptions
JAVA_OPTS=$JAVA_OPTS\ -XX:G1MaxNewSizePercent=30

echo $JAVA_OPTS

java $JAVA_OPTS -jar app.jar
