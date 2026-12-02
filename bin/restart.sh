# This file is part of qKnow.
#
# Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
#
# Use, reproduction, modification, and distribution of this file are
# subject to the terms of the LICENSE file in the project root directory.
#
# For both commercial and non-commercial use, you must comply with the
# requirements in LICENSE to retain the qKnow logo, copyright notices,
# license notices, and attribution information. Any removal, concealment,
# obscuring, replacement, or modification of such marks or notices requires
# a separate commercial license obtained in advance from
# Jiangsu Qiantong Technology Co., Ltd.
#
# When reproducing, modifying, or distributing this file or derivative
# source code, you must retain this file header notice in its entirety.
#
# This notice is a summary of the license terms. The LICENSE file governs
# the specific rights and obligations.
#
# Commercial licensing inquiries: https://docs.qknow.tech/business/policy.html

!/bin/sh
#filename: restart.sh

echo "stoping ..."
pid=`jps -l | grep 'qknow-server*' | awk '{print $1}'`
if [ ! $pid ]; then
    echo "no such service."
else
    echo "find service. pid=$pid"
    kill -9 $pid
    echo "stop success."
fi

echo "starting ..."
nohup java  -Xms256m -Xmx1024m -server -jar -Djava.security.egd=file:/dev/./urandom -Dspring.profiles.active=prod qknow-server.jar >>/dev/null &

# nohup java  -Xms64m -Xmx128m -jar -Djava.security.egd=file:/dev/./urandom qknow-server.jar >>/dev/null &
pid=`jps -l | grep 'qknow-server*' | awk '{print $1}'`
echo "start success. pid=$pid"

