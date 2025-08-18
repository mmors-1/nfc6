#!/bin/bash

# add new sh file for first time, you should pull commond for the file in terminal. eg: chmod a+x autoGetGitLog.sh

function help()
{
	echo "~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~"
	echo "${0}"
	echo "输出文件：YYYY-MM-DD_gitlog.txt"
	echo "支持提交编号参数（commit id）方式："
	echo "如果只输入一个 commit id 参数，则默认此参数为start起始参数，自动获取当前目录的最后一个log的commit id为end结束参数"
	echo "Usage ${0} [start commit id] [end commit id]"
	echo "例子1：${0} 43cb2e8"
	echo "例子2：${0} 43cb2e8 ee5db4c"
	echo "~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~ ~"
}

# 删除无用的字符
function do_del_words()
{
	local curfile=${1}
	sed "s/\///g" -i ${curfile}
	sed "s/* //g" -i ${curfile}
	sed "s/|_//g" -i ${curfile}
	sed "s/| //g" -i ${curfile}
	sed "s/|  //g" -i ${curfile}
	sed "/^[[:space:]]*$/d" -i ${curfile}
	return 0
}

# 获取需要的行
function do_read_lines()
{
	local infile=${1}
	local outfile=${2}
	local keywordstart=${3}
	local keywordend=${4}
	local startline=`grep -n "${keywordend}" ${infile} | head -n 1 | cut -f1 -d:`
	local endline=`grep -n "${keywordstart}" ${infile} | head -n 1 | cut -f1 -d:`
	echo "${startline},${endline}"
	if [ "${startline}" == "" -o "${endline}" == "" ];then
		echo "Warring: ${keywordstart} or ${keywordend} can be found in ${curfile}" 
	else
		sed -n "${startline},${endline}p" ${infile} >> ${outfile}
	fi
	return 0
}

function do_main()
{
	if [ "${1}" = "-h" -o "${1}" = "" ]; then
		help
		exit
	fi

	echo -e "\033[31m ~ ~ ~ ~ ~ 如有异常，请输入字母：q ~ ~ ~ ~ ~ \033[0m"
	echo "正在判断输入参数是否有效："
	local startid=$1
	local endid=$2
	local newid=`git log -1 --pretty=format:"%h"`
	if [ "${endid}" = "" ]; then
		endid=${newid}
	fi
	git log -1 --pretty=format:"%h" ${startid} &&
	git log -1 --pretty=format:"%h" ${endid}
	if [ $? -ne 0 ]; then
		echo "id error !"
		return 1
	fi

	echo "正在导出 git log --start id=\"${startid}\" --end id=\"${endid}\", 请稍候..."
	local gitlogfile=`date +%Y-%m-%d`_gitlog.txt
	local gitlogmergefile=`date +%Y-%m-%d`_gitlog_merge.txt
	local gitlognomergefile=`date +%Y-%m-%d`_gitlog_nomerge.txt

	# --no-merges
	git log --graph --no-merges --pretty=format:"%h - %an(%ad):  %s" --date=iso "${startid}" "${newid}" | sed "s/ +0800//" > ${gitlognomergefile}
	# 删除无用的字符
	do_del_words ${gitlognomergefile}

	# --merges
	git log --graph --merges --pretty=format:"%h - %an(%ad):  %s" --date=iso "${startid}" "${newid}" | sed "s/ +0800//" > ${gitlogmergefile}
	# 删除无用的字符
	do_del_words ${gitlogmergefile}

	# 合并最终的文件
	echo "--no-merges git logs:" > ${gitlogfile}
	# 获取需要的行
	do_read_lines ${gitlognomergefile} ${gitlogfile} "${startid} - " "${endid} - "
	echo "--merges git logs:" >> ${gitlogfile}
	local startword=$(git log -1 --pretty=format:"%s" "${startid}")
	local endword=$(git log -1 --pretty=format:"%s" "${endid}")
	do_read_lines ${gitlogmergefile} ${gitlogfile} "${startword}" "${endword}"
	echo "成功导出 git log --start id=\"${startid}\" --end id=\"${endid}\", 请查看 ${gitlognomergefile}"
}

do_main "${1}" "${2}"

