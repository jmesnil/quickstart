SECRET_DIR=users-secret

rm -rf $SECRET_DIR
mkdir -p $SECRET_DIR
touch $SECRET_DIR/application-users.properties
touch $SECRET_DIR/application-roles.properties
touch $SECRET_DIR/mgmt-users.properties
touch $SECRET_DIR/mgmt-groups.properties

./target/server/bin/add-user.sh -a -u 'quickstartUser' -p 'quickstartPwd1!' -sc $SECRET_DIR

kubectl create secret generic users-secret \
  --from-file=$SECRET_DIR \
  --dry-run=client -o yaml | kubectl apply -f -
