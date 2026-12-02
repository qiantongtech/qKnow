#!/bin/sh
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
# filename: publish-server.sh
# 部署智能体构建平台

targetPath="/home/$USER/src/qKnow/qknow-server/target"
# 运行目录
runPath="/home/$USER/opt/qknow-server"

# publish
echo "Publishing qKnow admin ... The installation directory is $runPath"
cd $targetPath
cp qknow-server.jar $runPath
echo "Publish qKnow success! Now you can go to the installation directory($runPath) and restart the server."

cd $runPath
sh restart.sh

tail -f logs/info.log
