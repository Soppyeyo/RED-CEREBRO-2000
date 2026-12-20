#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
src=app/src/main/java/mx/redcerebro/jarvis
javac -d "$out" "$src"/{DeviceConversation,DeviceModelPolicy,AgendaIntent,PermissionReview,VisionLimits,OfficeReader,Agenda,DocumentReader,SlideExport,OfficeExport,AnswerPolicy,PrivateRecall,LocalDocument,FinanceMath,RecallIntent,LocalMath,ResourcePolicy,ConversationContext,ExperienceRank,TaskProfile,NexusReasoning,AgentPolicy,PrivateMemory,LearningPolicy,LocalAssistant,KnowledgeIndex,FreePolicy,Command,WakePhrase,Quota,NoticePolicy,Decision,Experience}.java tests/*.java
for file in tests/*Test.java; do
  name=$(basename "$file" .java)
  pkg=$(sed -n 's/^package \([a-zA-Z0-9_.]*\);.*/\1/p' "$file")
  java -cp "$out" "${pkg:+$pkg.}$name"
done
