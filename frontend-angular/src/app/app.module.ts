import { NgModule } from '@angular/core'; import { BrowserModule } from '@angular/platform-browser'; import { FormsModule } from '@angular/forms';
import { AppComponent } from './app.component'; import { UploadComponent } from './upload/upload.component'; import { ChatComponent } from './chat/chat.component';
@NgModule({ declarations:[AppComponent,UploadComponent,ChatComponent], imports:[BrowserModule,FormsModule], providers:[], bootstrap:[AppComponent] }) export class AppModule {}
