#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>
#include <dlfcn.h>
#include <math.h>
typedef struct sqlite3 sqlite3;
typedef struct sqlite3_stmt sqlite3_stmt;
typedef int (*open_f)(const char*,sqlite3**,int,const char*);
typedef int (*prepare_f)(sqlite3*,const char*,int,sqlite3_stmt**,const char**);
typedef int (*step_f)(sqlite3_stmt*);
typedef int (*int_f)(sqlite3_stmt*,int);
typedef long long (*int64_f)(sqlite3_stmt*,int);
typedef const unsigned char* (*text_f)(sqlite3_stmt*,int);
typedef int (*finalize_f)(sqlite3_stmt*);
typedef int (*close_f)(sqlite3*);
typedef const char* (*errmsg_f)(sqlite3*);
#define GET(T,name) T name=(T)dlsym(lib,"sqlite3_" #name);if(!name){fprintf(stderr,"Missing symbol " #name "\n");return 2;}
int main(int argc,char **argv){
 const char *path="/data/user/0/org.breezyweather/databases/breezyweather.db";
 if(argc>1)path=argv[1];
 void *lib=dlopen("libsqlite.so",RTLD_NOW);
 if(!lib)lib=dlopen("/system/lib64/libsqlite.so",RTLD_NOW);
 if(!lib){fprintf(stderr,"sqlite unavailable: %s\n",dlerror());return 2;}
 GET(open_f,open_v2);GET(prepare_f,prepare_v2);GET(step_f,step);
 GET(int_f,column_int);GET(int64_f,column_int64);GET(text_f,column_text);
 GET(finalize_f,finalize);GET(close_f,close);GET(errmsg_f,errmsg);
 sqlite3 *db=0;int rc=open_v2(path,&db,1,NULL);
 if(rc){fprintf(stderr,"open failed %d: %s\n",rc,db?errmsg(db):"null");return 3;}
 sqlite3_stmt* st=0;
 const char* sql="SELECT temperature,weather_code,weather_text,refresh_time FROM weathers WHERE location_formatted_id='CURRENT_POSITION' LIMIT 1";
 rc=prepare_v2(db,sql,-1,&st,NULL);
 if(rc){fprintf(stderr,"query failed %d: %s\n",rc,errmsg(db));close(db);return 4;}
 rc=step(st);
 if(rc!=100){fprintf(stderr,"weather row missing: %d %s\n",rc,errmsg(db));finalize(st);close(db);return 5;}
 int dc=column_int(st,0);long long updated=column_int64(st,3);
 const unsigned char* code=column_text(st,1);
 const unsigned char* description=column_text(st,2);
 long long age=(long long)time(NULL)-updated/1000;
 int fah=(int)lround((double)dc*9.0/50.0+32.0);
 printf("temp_deci_c=%d\ntemp_f=%d\ncode=%s\ncondition=%s\nupdated_ms=%lld\nage_seconds=%lld\n",dc,fah,code?(char*)code:"",description?(char*)description:"",updated,age);
 finalize(st);
 char sqldaylight[300];
 snprintf(sqldaylight,sizeof(sqldaylight),"SELECT daylight FROM hourlys WHERE location_formatted_id='CURRENT_POSITION' ORDER BY ABS(date - %lld) LIMIT 1",(long long)time(NULL)*1000LL);
 sqlite3_stmt* day=0;
 if(prepare_v2(db,sqldaylight,-1,&day,NULL)==0){
   if(step(day)==100)printf("is_daylight=%d\n",column_int(day,0));
   finalize(day);
 }
 close(db);dlclose(lib);return 0;
}
