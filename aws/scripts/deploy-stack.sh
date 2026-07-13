#!/usr/bin/env bash
# Provisiona a stack CI/CD da API Escola na AWS.
# Uso:
#   ./aws/scripts/deploy-stack.sh \
#     --profile minha-conta \
#     --region us-east-1 \
#     --github-owner meu-usuario \
#     --github-repo dojo \
#     --connection-arn arn:aws:codestar-connections:... \
#     --vpc-id vpc-xxxxxxxx \
#     --public-subnets subnet-aaa,subnet-bbb \
#     --private-subnets subnet-ccc,subnet-ddd

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
STACK_NAME="escola-pipeline"
TEMPLATE="${SCRIPT_DIR}/../cloudformation/pipeline.yaml"

AWS_PROFILE=""
AWS_REGION="us-east-1"
GITHUB_OWNER=""
GITHUB_REPO=""
GITHUB_BRANCH="main"
CONNECTION_ARN=""
VPC_ID=""
PUBLIC_SUBNETS=""
PRIVATE_SUBNETS=""
SOURCE_DIR="escola"

usage() {
  sed -n '2,6p' "$0"
  exit 1
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --profile) AWS_PROFILE="$2"; shift 2 ;;
    --region) AWS_REGION="$2"; shift 2 ;;
    --github-owner) GITHUB_OWNER="$2"; shift 2 ;;
    --github-repo) GITHUB_REPO="$2"; shift 2 ;;
    --github-branch) GITHUB_BRANCH="$2"; shift 2 ;;
    --connection-arn) CONNECTION_ARN="$2"; shift 2 ;;
    --vpc-id) VPC_ID="$2"; shift 2 ;;
    --public-subnets) PUBLIC_SUBNETS="$2"; shift 2 ;;
    --private-subnets) PRIVATE_SUBNETS="$2"; shift 2 ;;
    --source-dir) SOURCE_DIR="$2"; shift 2 ;;
    -h|--help) usage ;;
    *) echo "Opção desconhecida: $1"; usage ;;
  esac
done

required=(GITHUB_OWNER GITHUB_REPO CONNECTION_ARN VPC_ID PUBLIC_SUBNETS PRIVATE_SUBNETS)
for var in "${required[@]}"; do
  if [[ -z "${!var}" ]]; then
    echo "Parâmetro obrigatório ausente: ${var}"
    usage
  fi
done

AWS_ARGS=(--region "${AWS_REGION}")
if [[ -n "${AWS_PROFILE}" ]]; then
  AWS_ARGS+=(--profile "${AWS_PROFILE}")
fi

echo "Implantando stack ${STACK_NAME} em ${AWS_REGION}..."
aws cloudformation deploy \
  "${AWS_ARGS[@]}" \
  --stack-name "${STACK_NAME}" \
  --template-file "${TEMPLATE}" \
  --capabilities CAPABILITY_NAMED_IAM \
  --parameter-overrides \
    ProjectName=escola \
    GitHubOwner="${GITHUB_OWNER}" \
    GitHubRepo="${GITHUB_REPO}" \
    GitHubBranch="${GITHUB_BRANCH}" \
    GitHubConnectionArn="${CONNECTION_ARN}" \
    SourceDirectory="${SOURCE_DIR}" \
    VpcId="${VPC_ID}" \
    PublicSubnetIds="${PUBLIC_SUBNETS}" \
    PrivateSubnetIds="${PRIVATE_SUBNETS}"

echo "Stack implantada. Outputs:"
aws cloudformation describe-stacks \
  "${AWS_ARGS[@]}" \
  --stack-name "${STACK_NAME}" \
  --query 'Stacks[0].Outputs' \
  --output table
